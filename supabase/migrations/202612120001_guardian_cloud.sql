-- XFLUX Guardian cloud foundation
-- Apply in Supabase SQL Editor. Keep the evidence bucket private.
create extension if not exists pgcrypto;

create table if not exists public.guardian_devices (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete cascade,
  installation_id uuid not null,
  device_name text not null default 'Meu aparelho',
  platform text not null default 'android',
  app_version text,
  created_at timestamptz not null default now(),
  last_seen_at timestamptz,
  revoked_at timestamptz,
  unique (owner_id, installation_id)
);

create table if not exists public.guardian_events (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete cascade,
  device_id uuid not null references public.guardian_devices(id) on delete cascade,
  event_type text not null,
  detail text not null default '',
  occurred_at timestamptz not null,
  latitude double precision,
  longitude double precision,
  accuracy_m double precision,
  location_fix_at timestamptz,
  location_provider text,
  received_at timestamptz not null default now(),
  constraint guardian_events_latitude_range check (latitude is null or latitude between -90 and 90),
  constraint guardian_events_longitude_range check (longitude is null or longitude between -180 and 180),
  constraint guardian_events_accuracy_nonnegative check (accuracy_m is null or accuracy_m >= 0)
);

create index if not exists guardian_events_owner_time_idx
  on public.guardian_events (owner_id, occurred_at desc);
create index if not exists guardian_events_device_time_idx
  on public.guardian_events (device_id, occurred_at desc);

create table if not exists public.guardian_media (
  id uuid primary key default gen_random_uuid(),
  owner_id uuid not null references auth.users(id) on delete cascade,
  device_id uuid not null references public.guardian_devices(id) on delete cascade,
  storage_path text not null unique,
  media_kind text not null default 'photo',
  captured_at timestamptz,
  latitude double precision,
  longitude double precision,
  accuracy_m double precision,
  location_fix_at timestamptz,
  created_at timestamptz not null default now()
);

alter table public.guardian_devices enable row level security;
alter table public.guardian_events enable row level security;
alter table public.guardian_media enable row level security;

drop policy if exists "owners read own devices" on public.guardian_devices;
create policy "owners read own devices" on public.guardian_devices
  for select to authenticated using (owner_id = (select auth.uid()));
drop policy if exists "owners register own devices" on public.guardian_devices;
create policy "owners register own devices" on public.guardian_devices
  for insert to authenticated with check (owner_id = (select auth.uid()));
drop policy if exists "owners update own devices" on public.guardian_devices;
create policy "owners update own devices" on public.guardian_devices
  for update to authenticated using (owner_id = (select auth.uid()))
  with check (owner_id = (select auth.uid()));

drop policy if exists "owners read own events" on public.guardian_events;
create policy "owners read own events" on public.guardian_events
  for select to authenticated using (owner_id = (select auth.uid()));
drop policy if exists "devices insert own events" on public.guardian_events;
create policy "devices insert own events" on public.guardian_events
  for insert to authenticated with check (
    owner_id = (select auth.uid()) and exists (
      select 1 from public.guardian_devices d
      where d.id = device_id and d.owner_id = (select auth.uid()) and d.revoked_at is null
    )
  );

drop policy if exists "owners read own media metadata" on public.guardian_media;
create policy "owners read own media metadata" on public.guardian_media
  for select to authenticated using (owner_id = (select auth.uid()));
drop policy if exists "devices insert own media metadata" on public.guardian_media;
create policy "devices insert own media metadata" on public.guardian_media
  for insert to authenticated with check (
    owner_id = (select auth.uid()) and exists (
      select 1 from public.guardian_devices d
      where d.id = device_id and d.owner_id = (select auth.uid()) and d.revoked_at is null
    )
  );

insert into storage.buckets (id, name, public)
values ('guardian-evidence', 'guardian-evidence', false)
on conflict (id) do nothing;

drop policy if exists "owners read own evidence" on storage.objects;
create policy "owners read own evidence" on storage.objects
  for select to authenticated using (
    bucket_id = 'guardian-evidence'
    and (storage.foldername(name))[1] = (select auth.uid())::text
  );
drop policy if exists "devices upload own evidence" on storage.objects;
create policy "devices upload own evidence" on storage.objects
  for insert to authenticated with check (
    bucket_id = 'guardian-evidence'
    and (storage.foldername(name))[1] = (select auth.uid())::text
  );
drop policy if exists "owners delete own evidence" on storage.objects;
create policy "owners delete own evidence" on storage.objects
  for delete to authenticated using (
    bucket_id = 'guardian-evidence'
    and (storage.foldername(name))[1] = (select auth.uid())::text
  );

-- Never put the Supabase service-role key in the Android app or browser.
-- The Android client must use the anon/publishable key plus the signed-in user's JWT.
