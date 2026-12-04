package com.smarttrip.smarttrip.mapper;

import com.smarttrip.smarttrip.entity.BaseEntity;
import java.util.Objects;

final class MapperSupport {
    private MapperSupport() {}
    static Long idOf(BaseEntity entity) {
        return entity == null ? null : entity.getId();
    }
    static void requireMatchingId(Long requestedId, BaseEntity entity) {
        if (!Objects.equals(requestedId, idOf(entity))) {
            throw new IllegalArgumentException("Related entity ID mismatch");
        }
    }
}
