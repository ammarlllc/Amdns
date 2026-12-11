-- LunaParty Supabase PostgreSQL Schema
-- Run this SQL once in your Supabase SQL Editor to enable live multi-device sync across User & Admin APKs.

create table if not exists public.payment_settings (
  id text primary key,
  "ibanNumber" text not null,
  "sadaPayNumber" text not null,
  "accountHolderName" text not null,
  "offlineNotice" text not null,
  "updatedAtMs" bigint not null
);

create table if not exists public.users (
  id text primary key,
  "userId" text not null,
  "displayName" text not null,
  "avatarUrl" text default '',
  gender text not null,
  age bigint default 20,
  bio text default '',
  "distanceKm" double precision default 2.4,
  "vipLevel" bigint default 0,
  "activeBadge" text default '',
  badges jsonb default '[]'::jsonb,
  "animatedAvatarFrame" text default '',
  "unlockedRoomBackgrounds" jsonb default '[]'::jsonb,
  "customVoicePackUrl" text default '',
  "relationshipStatus" text default '',
  "relationshipPartnerName" text default '',
  online boolean default true,
  banned boolean default false,
  "voiceVerified" boolean default false,
  coins bigint default 0,
  diamonds bigint default 0,
  "followingCount" bigint default 0,
  "friendsCount" bigint default 0,
  "followersCount" bigint default 0,
  "visitorsCount" bigint default 0,
  "agencyId" text default '',
  "coverPhotos" jsonb default '[]'::jsonb,
  "privateAlbum" jsonb default '[]'::jsonb,
  "profileTags" jsonb default '["Romance"]'::jsonb,
  "voiceIntroUrl" text default '',
  "heightCm" text default '',
  "weightKg" text default '',
  "fieldOfWork" text default '',
  "occupation" text default '',
  "nationality" text default 'Pakistan',
  "currentAddress" text default 'Pakistan',
  "birthday" text default '',
  "roomLevelBadge" bigint default 1,
  "honorPoints" bigint default 0,
  "createdAtMs" bigint not null,
  "updatedAtMs" bigint not null
);

create table if not exists public.moments (
  id text primary key,
  "authorId" text not null,
  "authorName" text not null,
  "authorAvatar" text default '',
  "authorGender" text default 'FEMALE',
  "authorVipLevel" bigint default 0,
  "authorFrame" text default '',
  "authorBadge" text default '',
  caption text not null,
  "mediaUrl" text default '',
  "mediaType" text default 'TEXT',
  "durationSec" bigint default 0,
  "distanceKm" double precision default 1.8,
  "likesCount" bigint default 0,
  "commentsCount" bigint default 0,
  active boolean default true,
  "createdAtMs" bigint not null,
  "updatedAtMs" bigint not null
);

create table if not exists public.moment_comments (
  id text primary key,
  "momentId" text not null,
  "authorId" text not null,
  "authorName" text not null,
  text text not null,
  "createdAtMs" bigint not null
);

create table if not exists public.rooms (
  id text primary key,
  "hostId" text not null,
  "hostName" text not null,
  "hostAvatar" text default '',
  "hostGender" text default 'FEMALE',
  "hostVipLevel" bigint default 0,
  "hostBadge" text default '',
  "hostFrame" text default '',
  title text not null,
  "hostBio" text default '',
  category text default 'Chat',
  "coverUrl" text default '',
  "roomLevel" bigint default 1,
  "listenerCount" bigint default 1,
  "backgroundTheme" text default 'DEFAULT',
  active boolean default true,
  "createdAtMs" bigint not null,
  "updatedAtMs" bigint not null
);

create table if not exists public.room_seats (
  id text primary key,
  "roomId" text not null,
  "seatIndex" bigint not null,
  "occupantId" text default '',
  "occupantName" text default '',
  "occupantAvatar" text default '',
  "occupantVipLevel" bigint default 0,
  "occupantFrame" text default '',
  "occupantBadge" text default '',
  muted boolean default false,
  speaking boolean default false,
  locked boolean default false,
  "updatedAtMs" bigint not null
);

create table if not exists public.room_messages (
  id text primary key,
  "roomId" text not null,
  "senderId" text not null,
  "senderName" text not null,
  "senderVipLevel" bigint default 0,
  "senderBadge" text default '',
  "senderFrame" text default '',
  "senderVoicePack" text default '',
  text text not null,
  type text default 'CHAT',
  "giftName" text default '',
  "giftCoins" bigint default 0,
  "createdAtMs" bigint not null
);

create table if not exists public.conversations (
  id text primary key,
  "participantUids" jsonb default '[]'::jsonb,
  "participantNames" jsonb default '{}'::jsonb,
  "participantAvatars" jsonb default '{}'::jsonb,
  "favoriteBy" jsonb default '[]'::jsonb,
  "lastMessage" text default '',
  "lastSenderId" text default '',
  "unreadCounts" jsonb default '{}'::jsonb,
  "messageCount" bigint default 0,
  "createdAtMs" bigint not null,
  "updatedAtMs" bigint not null
);

create table if not exists public.private_messages (
  id text primary key,
  "conversationId" text not null,
  "participantUids" jsonb default '[]'::jsonb,
  "senderId" text not null,
  "senderName" text not null,
  text text not null,
  type text default 'TEXT',
  "coinsSpent" bigint default 0,
  "createdAtMs" bigint not null
);

create table if not exists public.matches (
  id text primary key,
  "participantUids" jsonb default '[]'::jsonb,
  "userAId" text not null,
  "userAName" text not null,
  "userBId" text not null,
  "userBName" text not null,
  status text default 'MATCHED',
  "createdAtMs" bigint not null,
  "updatedAtMs" bigint not null
);

create table if not exists public.coin_packages (
  id text primary key,
  coins bigint not null,
  "pricePkr" bigint not null,
  "googleProductId" text default 'coins_600',
  "badgeTag" text default '',
  "sortOrder" bigint default 0,
  active boolean default true,
  "updatedAtMs" bigint not null
);

create table if not exists public.resellers (
  id text primary key,
  "resellerUserId" text not null,
  "displayName" text not null,
  "avatarUrl" text default '',
  "badgeLabel" text default 'Reseller',
  online boolean default true,
  "discountNote" text default '',
  "contactHandle" text default '',
  "ibanOverride" text default '',
  "sadaPayOverride" text default '',
  active boolean default true,
  "updatedAtMs" bigint not null
);

create table if not exists public.topup_requests (
  id text primary key,
  "userId" text not null,
  "userName" text not null,
  "packageId" text default '',
  coins bigint not null,
  "pricePkr" bigint default 0,
  "paymentMethod" text not null,
  "referenceCode" text default '',
  "ibanTarget" text default '',
  "sadaPayTarget" text default '',
  status text default 'COMPLETED',
  "createdAtMs" bigint not null,
  "updatedAtMs" bigint not null
);

create table if not exists public.agencies (
  id text primary key,
  name text not null,
  "ownerId" text not null,
  "ownerName" text not null,
  "memberCount" bigint default 1,
  "totalDiamonds" bigint default 0,
  active boolean default true,
  "createdAtMs" bigint not null,
  "updatedAtMs" bigint not null
);

create table if not exists public.withdrawals (
  id text primary key,
  "userId" text not null,
  "userName" text not null,
  "agencyId" text default '',
  diamonds bigint not null,
  "payoutPkr" bigint not null,
  "payoutMethod" text default 'SADAPAY',
  "accountInfo" text not null,
  status text default 'PENDING',
  "createdAtMs" bigint not null,
  "updatedAtMs" bigint not null
);

create table if not exists public.voice_packs (
  id text primary key,
  "targetType" text not null,
  "targetKey" text not null,
  title text not null,
  "assetFileName" text not null,
  "cloudAudioUrl" text default '',
  active boolean default true,
  "updatedAtMs" bigint not null
);

create table if not exists public.verification_logs (
  id text primary key,
  "userId" text not null,
  "userName" text not null,
  "selectedGender" text not null,
  "detectedGender" text not null,
  "estimatedPitchHz" double precision default 0,
  "aiSummary" text default '',
  passed boolean default false,
  "createdAtMs" bigint not null
);

create table if not exists public.visitors (
  id text primary key,
  "targetUserId" text not null,
  "visitorId" text not null,
  "visitorName" text not null,
  "visitorAvatar" text default '',
  "visitedAtMs" bigint not null
);
