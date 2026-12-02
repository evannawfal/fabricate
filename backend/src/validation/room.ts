import { ROOM_LIMITS } from '../models/room.js';
import { checkBodyFields, invalid, parseIdList, parseText, valid, type ValidationResult } from './common.js';

export interface RoomInput {
  name: string;
  friendIds: string[];
  // Left out when the host shares their whole closet.
  sharedItemIds?: string[];
}

export function validateRoomInput(body: unknown): ValidationResult<RoomInput> {
  const fields = checkBodyFields(body, ['name', 'friendIds', 'sharedItemIds']);
  if (!fields.ok) return invalid(fields.error);
  const name = parseText(fields.value.name, 'name', ROOM_LIMITS.nameLength);
  if (!name.ok) return invalid(name.error);
  const friendIds = parseIdList(fields.value.friendIds, 'friendIds', ROOM_LIMITS.maxFriends);
  if (!friendIds.ok) return invalid(friendIds.error);
  if (fields.value.sharedItemIds === undefined) return valid({ name: name.value, friendIds: friendIds.value });
  const sharedItemIds = parseIdList(fields.value.sharedItemIds, 'sharedItemIds', ROOM_LIMITS.maxSharedItems);
  if (!sharedItemIds.ok) return invalid(sharedItemIds.error);
  return valid({ name: name.value, friendIds: friendIds.value, sharedItemIds: sharedItemIds.value });
}
