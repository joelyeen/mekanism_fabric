package io.github.joelyeen.mekanismfabric.compat.attachment.inject;

import io.github.joelyeen.mekanismfabric.compat.attachment.AttachmentType;
import java.util.Optional;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.attachment.v1.AttachmentTarget;
import org.jspecify.annotations.Nullable;

/**
 * Injected into Level, BlockEntity, Entity and ChunkAccess to provide NeoForge's {@code getData}/{@code setData}
 * on top of Fabric's attachment targets.
 */
public interface IAttachmentHolder {

    private AttachmentTarget attachmentTarget() {
        if (this instanceof AttachmentTarget target) {
            return target;
        }
        throw new UnsupportedOperationException(getClass().getName() + " does not support data attachments");
    }

    /** Attachment syncing is declared when the attachment type is registered; this stays a no-op until that is wired up. */
    default <T> void syncData(Supplier<? extends AttachmentType<T>> type) {
    }

    default <T> T getData(Supplier<? extends AttachmentType<T>> type) {
        return getData(type.get());
    }

    default <T> T getData(AttachmentType<T> type) {
        return attachmentTarget().getAttachedOrCreate(type.fabric());
    }

    default <T> @Nullable T getExistingDataOrNull(Supplier<? extends AttachmentType<T>> type) {
        return getExistingDataOrNull(type.get());
    }

    default <T> @Nullable T getExistingDataOrNull(AttachmentType<T> type) {
        return attachmentTarget().getAttached(type.fabric());
    }

    default <T> Optional<T> getExistingData(Supplier<? extends AttachmentType<T>> type) {
        return Optional.ofNullable(getExistingDataOrNull(type.get()));
    }

    default <T> boolean hasData(Supplier<? extends AttachmentType<T>> type) {
        return hasData(type.get());
    }

    default <T> boolean hasData(AttachmentType<T> type) {
        return attachmentTarget().hasAttached(type.fabric());
    }

    default <T> @Nullable T setData(Supplier<? extends AttachmentType<T>> type, T data) {
        return setData(type.get(), data);
    }

    default <T> @Nullable T setData(AttachmentType<T> type, T data) {
        return attachmentTarget().setAttached(type.fabric(), data);
    }

    default <T> @Nullable T removeData(Supplier<? extends AttachmentType<T>> type) {
        return removeData(type.get());
    }

    default <T> @Nullable T removeData(AttachmentType<T> type) {
        return attachmentTarget().removeAttached(type.fabric());
    }
}
