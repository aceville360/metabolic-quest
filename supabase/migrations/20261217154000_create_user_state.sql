-- Metabolic Quest cloud storage.
-- One private JSON document per Supabase Auth user.
-- The browser only ever uses the publishable API key; RLS enforces ownership.

create table if not exists public.user_state (
  user_id uuid primary key references auth.users(id) on delete cascade,
  state jsonb not null default '{}'::jsonb check (jsonb_typeof(state) = 'object'),
  schema_version integer not null default 1,
  updated_at timestamptz not null default now()
);

comment on table public.user_state is 'Private app state for each Metabolic Quest user. One row per auth.users row.';

alter table public.user_state enable row level security;

revoke all on table public.user_state from anon, authenticated;
grant select, insert, update, delete on table public.user_state to authenticated;

create policy "user_state_select_own"
  on public.user_state
  for select
  to authenticated
  using ((select auth.uid()) = user_id);

create policy "user_state_insert_own"
  on public.user_state
  for insert
  to authenticated
  with check ((select auth.uid()) = user_id);

create policy "user_state_update_own"
  on public.user_state
  for update
  to authenticated
  using ((select auth.uid()) = user_id)
  with check ((select auth.uid()) = user_id);

create policy "user_state_delete_own"
  on public.user_state
  for delete
  to authenticated
  using ((select auth.uid()) = user_id);

create or replace function public.touch_user_state_updated_at()
returns trigger
language plpgsql
set search_path = ''
as $$
begin
  new.updated_at = now();
  return new;
end;
$$;

drop trigger if exists user_state_touch_updated_at on public.user_state;
create trigger user_state_touch_updated_at
  before update on public.user_state
  for each row execute function public.touch_user_state_updated_at();
