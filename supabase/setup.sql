-- Skardu Wheel backend setup.
-- Paste this whole file into Supabase > SQL Editor > New query, then click Run. Run it once.

-- 1. Advertisements table, with the same rules the app checks.
create table if not exists public.ads (
  id           bigint generated always as identity primary key,
  created_at   timestamptz not null default now(),
  vehicle_type text   not null check (vehicle_type in ('Car', 'Motorcycle')),
  title        text   not null check (char_length(title) between 2 and 60),
  year         int    not null check (year between 1960 and 2100),
  price        bigint not null check (price between 1000 and 9999999999),
  location     text   not null check (location in ('Skardu', 'Kharmang', 'Shigar', 'Roundu', 'Khaplu')),
  phone        text   not null check (phone ~ '^03[0-9]{9}$'),
  image_url    text   not null,
  thumb_url    text   not null
);

create index if not exists ads_created_at_idx on public.ads (created_at desc);

-- 2. Anyone can read ads and post ads. Nobody can edit or delete through the app;
--    you remove ads yourself from the Supabase Table Editor.
alter table public.ads enable row level security;

drop policy if exists "Anyone can read ads" on public.ads;
create policy "Anyone can read ads" on public.ads
  for select to anon, authenticated using (true);

drop policy if exists "Anyone can post ads" on public.ads;
create policy "Anyone can post ads" on public.ads
  for insert to anon, authenticated
  with check (image_url like '%/storage/v1/object/public/vehicle-photos/%');

-- 3. Public photo storage: JPEG only, max 2 MB per file (the app uploads ~150 KB).
insert into storage.buckets (id, name, public, file_size_limit, allowed_mime_types)
values ('vehicle-photos', 'vehicle-photos', true, 2097152, array['image/jpeg'])
on conflict (id) do update
  set public = true, file_size_limit = 2097152, allowed_mime_types = array['image/jpeg'];

drop policy if exists "Anyone can upload vehicle photos" on storage.objects;
create policy "Anyone can upload vehicle photos" on storage.objects
  for insert to anon, authenticated
  with check (bucket_id = 'vehicle-photos');
