import { Schema, model, type HydratedDocument, type InferSchemaType } from 'mongoose';

export const ROOM_LIMITS = {
  nameLength: 100,
  maxFriends: 20,
  maxSharedItems: 500,
  messageLength: 1000,
  recentMessages: 50,
  lifetimeSeconds: 2 * 24 * 60 * 60,
} as const;

const roomSchema = new Schema(
  {
    name: { type: String, required: true, trim: true, maxlength: ROOM_LIMITS.nameLength },
    host: { type: Schema.Types.ObjectId, ref: 'User', required: true },
    members: [{ type: Schema.Types.ObjectId, ref: 'User', required: true }],
    outfitItems: [{ type: Schema.Types.ObjectId, ref: 'ClothingItem' }],
    // The host's items that members can style with. Not set when the host shares their whole closet.
    sharedItems: { type: [{ type: Schema.Types.ObjectId, ref: 'ClothingItem' }], default: undefined },
  },
  { timestamps: true }
);

roomSchema.index({ members: 1, updatedAt: -1 });
// MongoDB deletes rooms, and their messages below, once they're older than their lifetime.
roomSchema.index({ createdAt: 1 }, { expireAfterSeconds: ROOM_LIMITS.lifetimeSeconds });

export type RoomDocument = HydratedDocument<InferSchemaType<typeof roomSchema>>;

export const Room = model('Room', roomSchema);

// The ids of the items the host shared, or undefined when they share their whole closet.
export function sharedItemIdsOf(room: RoomDocument): string[] | undefined {
  return room.sharedItems?.map(String);
}

// Rooms made before rooms had hosts were created by their first member.
export function hostIdOf(room: RoomDocument): string {
  return String(room.host ?? room.members[0]);
}

const messageSchema = new Schema(
  {
    room: { type: Schema.Types.ObjectId, ref: 'Room', required: true },
    sender: { type: Schema.Types.ObjectId, ref: 'User', required: true },
    senderName: { type: String, required: true },
    text: { type: String, required: true, maxlength: ROOM_LIMITS.messageLength },
  },
  { timestamps: { createdAt: true, updatedAt: false } }
);

messageSchema.index({ room: 1, createdAt: -1 });
messageSchema.index({ createdAt: 1 }, { expireAfterSeconds: ROOM_LIMITS.lifetimeSeconds });

export type MessageDocument = HydratedDocument<InferSchemaType<typeof messageSchema>>;

export const Message = model('Message', messageSchema);

export interface MessageResponse {
  id: string;
  roomId: string;
  senderId: string;
  senderName: string;
  text: string;
  createdAt: Date;
}

export function toMessageResponse(message: MessageDocument): MessageResponse {
  return {
    id: message._id.toString(),
    roomId: message.room.toString(),
    senderId: message.sender.toString(),
    senderName: message.senderName,
    text: message.text,
    createdAt: message.createdAt,
  };
}
