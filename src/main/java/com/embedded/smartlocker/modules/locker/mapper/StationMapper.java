package com.embedded.smartlocker.modules.locker.mapper;

import com.embedded.smartlocker.modules.locker.dto.request.StationRequest;
import com.embedded.smartlocker.modules.locker.dto.response.StationResponse;
import com.embedded.smartlocker.modules.locker.entity.Station;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface StationMapper {

    Station toEntity(StationRequest request);

    StationResponse toResponse(Station station);

    void updateEntityFromRequest(StationRequest request, @MappingTarget Station station);
}