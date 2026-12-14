package com.kapil.timecapsule.data.entity;

public final class Enums {
    private Enums() {}
    public enum CapsuleStatus { DRAFT, LOCKED, UNLOCKED, ARCHIVED }
    public enum ContentType { MESSAGE, PREDICTION, MEMORY, LINK, NOTE }
    public enum MemberRole { OWNER, CONTRIBUTOR, VIEWER }
    public enum InvitationStatus { PENDING, ACCEPTED, REJECTED }
    public enum RuleType { DATE, MEMBER_APPROVAL, CONTENT_COUNT, MANUAL }
    public enum NotificationType { INVITATION, CAPSULE_LOCKED, CAPSULE_UNLOCKED, REMINDER, GENERAL }
}
