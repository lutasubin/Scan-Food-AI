import { createClient } from "https://esm.sh/@supabase/supabase-js@2.49.1";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers":
    "authorization, x-client-info, apikey, content-type",
};

const MAX_IMAGE_BASE64_CHARS = 2_800_000;
const GEMINI_MODEL = "gemini-2.5-flash-lite";

type RequestBody = {
  promptVersion?: string;
  language?: string;
  imageBase64?: string;
  mimeType?: string;
  clientId?: string;
  deviceFingerprint?: string;
  timezone?: string;
};

Deno.serve(async (req) => {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  if (req.method !== "POST") {
    return jsonError("method_not_allowed", 405);
  }

  let body: RequestBody;
  try {
    body = await req.json();
  } catch {
    return jsonError("invalid_json", 400);
  }

  const promptVersion = body.promptVersion?.trim() ?? "";
  const dailyLimit = parseDailyLimit();

  try {
    if (promptVersion === "food_quota_peek_v1") {
      return await handleQuotaPeek(body, dailyLimit);
    }
    if (promptVersion === "food_nutrition_v1") {
      return await handleFoodNutrition(body, dailyLimit);
    }
    return jsonError("unsupported_prompt_version", 400);
  } catch (e) {
    console.error(e);
    const message = e instanceof Error ? e.message : "internal_error";
    if (message === "daily_scan_quota_exceeded") {
      return jsonError("daily_scan_quota_exceeded", 429);
    }
    if (message === "missing_device_fingerprint" || message === "missing_client_id") {
      return jsonError(message, 400);
    }
    if (message === "invalid_ai_response") {
      return jsonError("invalid_ai_response", 502);
    }
    return jsonError("api_failure", 500, message);
  }
});

function parseDailyLimit(): number {
  const raw = Deno.env.get("FOOD_SCAN_DAILY_PER_DEVICE") ?? "5";
  const n = Number.parseInt(raw, 10);
  return Number.isFinite(n) && n > 0 ? n : 5;
}

function validateDevice(body: RequestBody): {
  clientId: string;
  deviceFingerprint: string;
  timezone: string;
} {
  const clientId = body.clientId?.trim() ?? "";
  const deviceFingerprint = body.deviceFingerprint?.trim() ?? "";
  const timezone = body.timezone?.trim() || "UTC";

  if (!clientId || clientId.length < 16) {
    throw new Error("missing_client_id");
  }
  if (!/^[a-fA-F0-9]{64}$/.test(deviceFingerprint)) {
    throw new Error("missing_device_fingerprint");
  }

  return { clientId, deviceFingerprint, timezone };
}

async function handleQuotaPeek(body: RequestBody, dailyLimit: number): Promise<Response> {
  const { clientId, deviceFingerprint, timezone } = validateDevice(body);
  const supabase = createServiceClient();
  const quota = await rpcPeek(supabase, deviceFingerprint, timezone, dailyLimit);
  return jsonOk({
    clientId,
    deviceFingerprint,
    timezone,
    ...quota,
  });
}

async function handleFoodNutrition(body: RequestBody, dailyLimit: number): Promise<Response> {
  const { clientId, deviceFingerprint, timezone } = validateDevice(body);
  const language = body.language?.trim() || "vi";
  const imageBase64 = body.imageBase64?.trim() ?? "";
  const mimeType = body.mimeType?.trim() || "image/jpeg";

  if (!imageBase64) {
    return jsonError("missing_image", 400);
  }
  if (imageBase64.length > MAX_IMAGE_BASE64_CHARS) {
    return jsonError("image_too_large", 413);
  }

  const supabase = createServiceClient();
  const peek = await rpcPeek(supabase, deviceFingerprint, timezone, dailyLimit);
  if (peek.remaining <= 0) {
    return jsonError("daily_scan_quota_exceeded", 429, undefined, peek);
  }

  const geminiKey = Deno.env.get("GEMINI_API_KEY");
  if (!geminiKey) {
    return jsonError("server_not_ready", 503);
  }

  const geminiJson = await callGemini(geminiKey, language, imageBase64, mimeType);
  const nutrition = parseNutritionJson(geminiJson);
  const quota = await rpcConsume(supabase, deviceFingerprint, clientId, timezone, dailyLimit);

  return jsonOk({
    nutrition,
    quota,
    gemini: geminiJson,
  });
}

function createServiceClient() {
  const url = Deno.env.get("SUPABASE_URL");
  const key = Deno.env.get("SUPABASE_SERVICE_ROLE_KEY");
  if (!url || !key) {
    throw new Error("server_not_ready");
  }
  return createClient(url, key, { auth: { persistSession: false } });
}

async function rpcPeek(
  supabase: ReturnType<typeof createClient>,
  deviceFingerprint: string,
  timezone: string,
  dailyLimit: number,
) {
  const { data, error } = await supabase.rpc("peek_food_scan_device_quota", {
    p_device_fingerprint: deviceFingerprint,
    p_timezone: timezone,
    p_daily_limit: dailyLimit,
  });
  if (error) {
    throw new Error(error.message);
  }
  return data as Record<string, unknown>;
}

async function rpcConsume(
  supabase: ReturnType<typeof createClient>,
  deviceFingerprint: string,
  clientId: string,
  timezone: string,
  dailyLimit: number,
) {
  const { data, error } = await supabase.rpc("consume_food_scan_device_quota", {
    p_device_fingerprint: deviceFingerprint,
    p_client_id: clientId,
    p_timezone: timezone,
    p_daily_limit: dailyLimit,
  });
  if (error) {
    if (error.message.includes("daily_scan_quota_exceeded")) {
      throw new Error("daily_scan_quota_exceeded");
    }
    throw new Error(error.message);
  }
  return data as Record<string, unknown>;
}

async function callGemini(
  apiKey: string,
  language: string,
  imageBase64: string,
  mimeType: string,
): Promise<unknown> {
  const prompt = buildFoodPrompt(language);
  const url =
    `https://generativelanguage.googleapis.com/v1beta/models/${GEMINI_MODEL}:generateContent?key=${apiKey}`;

  const res = await fetch(url, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({
      contents: [
        {
          parts: [
            { text: prompt },
            { inline_data: { mime_type: mimeType, data: imageBase64 } },
          ],
        },
      ],
      generationConfig: {
        responseMimeType: "application/json",
        temperature: 0.2,
      },
    }),
  });

  if (!res.ok) {
    const text = await res.text();
    console.error("Gemini error", res.status, text);
    throw new Error("api_failure");
  }

  return await res.json();
}

function buildFoodPrompt(language: string): string {
  return [
    "You are a nutrition expert. Analyze the food in the image.",
    `Respond in language code: ${language}.`,
    "Return ONLY valid JSON with English keys:",
    "{",
    '  "food_name": string,',
    '  "calories": number,',
    '  "protein": number,',
    '  "carbs": number,',
    '  "fat": number,',
    '  "summary": string,',
    '  "increase_tips": string[],',
    '  "reduce_tips": string[]',
    "}",
    "Numbers must be numeric JSON values, not strings.",
  ].join("\n");
}

function parseNutritionJson(geminiResponse: unknown): Record<string, unknown> {
  const text = extractGeminiText(geminiResponse);
  if (!text) {
    throw new Error("invalid_ai_response");
  }

  const cleaned = text.replace(/^```json\s*/i, "").replace(/^```\s*/i, "").replace(/```\s*$/i, "").trim();
  let parsed: Record<string, unknown>;
  try {
    parsed = JSON.parse(cleaned);
  } catch {
    throw new Error("invalid_ai_response");
  }

  const required = [
    "food_name",
    "calories",
    "protein",
    "carbs",
    "fat",
    "summary",
    "increase_tips",
    "reduce_tips",
  ];
  for (const key of required) {
    if (parsed[key] === undefined || parsed[key] === null) {
      throw new Error("invalid_ai_response");
    }
  }

  return parsed;
}

function extractGeminiText(geminiResponse: unknown): string | null {
  const root = geminiResponse as {
    candidates?: Array<{
      content?: { parts?: Array<{ text?: string }> };
    }>;
  };
  const parts = root.candidates?.[0]?.content?.parts;
  if (!parts?.length) return null;
  return parts.map((p) => p.text ?? "").join("").trim() || null;
}

function jsonOk(payload: unknown, status = 200): Response {
  return new Response(JSON.stringify({ ok: true, ...payload as object }), {
    status,
    headers: { ...corsHeaders, "Content-Type": "application/json" },
  });
}

function jsonError(
  error: string,
  status: number,
  debugMessage?: string,
  extra?: Record<string, unknown>,
): Response {
  return new Response(
    JSON.stringify({
      ok: false,
      error,
      debugMessage: debugMessage ?? null,
      ...extra ?? {},
    }),
    {
      status,
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    },
  );
}
