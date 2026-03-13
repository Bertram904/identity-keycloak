package com.embedded.smartlocker.modules.locker.mapper;

import com.embedded.smartlocker.modules.locker.dto.request.LockerRequest;
import com.embedded.smartlocker.modules.locker.dto.response.LockerResponse;
import com.embedded.smartlocker.modules.locker.entity.Locker;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LockerMapper {

    @Mapping(target = "isDeleted", constant = "false")
    @Mapping(target = "station", ignore = true)
    Locker toEntity(LockerRequest request);

    @Mapping(target = "stationId", source = "station.id")
    @Mapping(target = "stationCode", source = "station.code")
    LockerResponse toResponse(Locker locker);

    @Mapping(target = "station", ignore = true)
    void updateEntityFromRequest(LockerRequest request, @MappingTarget Locker locker);
}