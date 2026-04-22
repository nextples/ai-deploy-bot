package org.nextples.releasemanagementservice.domain.model;

public record ActorContext(
        AuthMode authMode,
        String actorTelegramUserId,
        String correlationId
) {

    public static ActorContext system() {
        return new ActorContext(AuthMode.SYSTEM, null, null);
    }

    public static ActorContext user(String actorTelegramUserId) {
        return new ActorContext(AuthMode.USER, actorTelegramUserId, null);
    }

    public boolean hasActor() {
        return actorTelegramUserId != null && !actorTelegramUserId.isBlank();
    }
}
