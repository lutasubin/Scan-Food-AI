-- scan_food project: daily food scan quota per device fingerprint

create table public.food_scan_device_daily (
  device_fingerprint text not null,
  scan_date date not null,
  scan_count integer not null default 0,
  client_id text,
  timezone text,
  updated_at timestamptz not null default now(),
  constraint food_scan_device_daily_pkey primary key (device_fingerprint, scan_date),
  constraint food_scan_device_daily_scan_count_nonneg check (scan_count >= 0)
);

create index food_scan_device_daily_scan_date_idx
  on public.food_scan_device_daily (scan_date);

alter table public.food_scan_device_daily enable row level security;

-- No policies: anon/authenticated cannot read/write; Edge uses service role.

create or replace function public.peek_food_scan_device_quota(
  p_device_fingerprint text,
  p_timezone text,
  p_daily_limit integer default 5
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_scan_date date;
  v_count integer;
  v_limit integer;
begin
  if p_device_fingerprint is null or length(trim(p_device_fingerprint)) = 0 then
    raise exception 'missing_device_fingerprint';
  end if;

  v_limit := greatest(coalesce(p_daily_limit, 5), 1);
  v_scan_date := (timezone(coalesce(nullif(trim(p_timezone), ''), 'UTC'), now()))::date;

  select scan_count into v_count
  from public.food_scan_device_daily
  where device_fingerprint = p_device_fingerprint
    and scan_date = v_scan_date;

  if not found then
    v_count := 0;
  end if;

  return jsonb_build_object(
    'scans_today', v_count,
    'remaining', greatest(v_limit - v_count, 0),
    'daily_limit', v_limit,
    'scan_date', v_scan_date
  );
end;
$$;

create or replace function public.consume_food_scan_device_quota(
  p_device_fingerprint text,
  p_client_id text,
  p_timezone text,
  p_daily_limit integer default 5
)
returns jsonb
language plpgsql
security definer
set search_path = public
as $$
declare
  v_scan_date date;
  v_count integer;
  v_limit integer;
begin
  if p_device_fingerprint is null or length(trim(p_device_fingerprint)) = 0 then
    raise exception 'missing_device_fingerprint';
  end if;

  v_limit := greatest(coalesce(p_daily_limit, 5), 1);
  v_scan_date := (timezone(coalesce(nullif(trim(p_timezone), ''), 'UTC'), now()))::date;

  select scan_count into v_count
  from public.food_scan_device_daily
  where device_fingerprint = p_device_fingerprint
    and scan_date = v_scan_date
  for update;

  if not found then
    v_count := 0;
  end if;

  if v_count >= v_limit then
    raise exception 'daily_scan_quota_exceeded';
  end if;

  insert into public.food_scan_device_daily (
    device_fingerprint,
    scan_date,
    scan_count,
    client_id,
    timezone,
    updated_at
  )
  values (
    p_device_fingerprint,
    v_scan_date,
    1,
    p_client_id,
    p_timezone,
    now()
  )
  on conflict (device_fingerprint, scan_date)
  do update set
    scan_count = public.food_scan_device_daily.scan_count + 1,
    client_id = excluded.client_id,
    timezone = excluded.timezone,
    updated_at = now()
  returning scan_count into v_count;

  return jsonb_build_object(
    'scans_today', v_count,
    'remaining', greatest(v_limit - v_count, 0),
    'daily_limit', v_limit,
    'scan_date', v_scan_date
  );
end;
$$;

revoke all on table public.food_scan_device_daily from public, anon, authenticated;
revoke all on function public.peek_food_scan_device_quota(text, text, integer) from public, anon, authenticated;
revoke all on function public.consume_food_scan_device_quota(text, text, text, integer) from public, anon, authenticated;

grant all on table public.food_scan_device_daily to service_role;
grant execute on function public.peek_food_scan_device_quota(text, text, integer) to service_role;
grant execute on function public.consume_food_scan_device_quota(text, text, text, integer) to service_role;
