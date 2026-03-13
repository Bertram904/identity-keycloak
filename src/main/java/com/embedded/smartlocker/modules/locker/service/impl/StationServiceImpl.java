package com.embedded.smartlocker.modules.locker.service.impl;

import com.embedded.smartlocker.core.common.ErrorCode;
import com.embedded.smartlocker.core.exception.CustomException;
import com.embedded.smartlocker.modules.locker.dto.request.StationRequest;
import com.embedded.smartlocker.modules.locker.dto.response.StationResponse;
import com.embedded.smartlocker.modules.locker.entity.Station;
import com.embedded.smartlocker.modules.locker.mapper.StationMapper;
import com.embedded.smartlocker.modules.locker.repository.StationRepository;
import com.embedded.smartlocker.modules.locker.service.StationService;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class StationServiceImpl implements StationService {

    StationRepository stationRepository;
    StationMapper stationMapper;

    @Override
    @Transactional
    public StationResponse createStation(StationRequest request) {
        if (stationRepository.existsByCode(request.code())) {
            throw new CustomException(ErrorCode.STATION_CODE_ALREADY_EXISTS);
        }
        if (stationRepository.existsByMacAddress(request.macAddress())) {
            throw new CustomException(ErrorCode.STATION_MAC_ALREADY_EXISTS);
        }

        Station station = stationMapper.toEntity(request);
        // Status mặc định đã là ONLINE nhờ @Builder.Default trong Entity

        station = stationRepository.save(station);
        log.info("Created new station with code: {} and MAC: {}", station.getCode(), station.getMacAddress());

        return stationMapper.toResponse(station);
    }

    @Override
    @Transactional
    public StationResponse updateStation(UUID id, StationRequest request) {
        Station station = stationRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.STATION_NOT_FOUND));

        // Kiểm tra xem Code mới có bị trùng với trạm KHÁC không
        if (!station.getCode().equals(request.code()) && stationRepository.existsByCode(request.code())) {
            throw new CustomException(ErrorCode.STATION_CODE_ALREADY_EXISTS);
        }

        // Kiểm tra xem MAC mới có bị trùng với trạm KHÁC không (VD: Gắn nhầm board)
        if (!station.getMacAddress().equals(request.macAddress()) && stationRepository.existsByMacAddress(request.macAddress())) {
            throw new CustomException(ErrorCode.STATION_MAC_ALREADY_EXISTS);
        }

        stationMapper.updateEntityFromRequest(request, station);
        return stationMapper.toResponse(stationRepository.save(station));
    }

    @Override
    public StationResponse getStationById(UUID id) {
        return stationRepository.findById(id)
                .map(stationMapper::toResponse)
                .orElseThrow(() -> new CustomException(ErrorCode.STATION_NOT_FOUND));
    }

    @Override
    public List<StationResponse> getAllStations() {
        return stationRepository.findAll().stream()
                .map(stationMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteStation(UUID id) {
        Station station = stationRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.STATION_NOT_FOUND));

        stationRepository.delete(station); // Kích hoạt @SQLDelete (Soft Delete)
        log.info("Soft deleted station ID: {}", id);
    }
}