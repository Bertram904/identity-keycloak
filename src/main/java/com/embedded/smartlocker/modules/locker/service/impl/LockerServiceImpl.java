package com.embedded.smartlocker.modules.locker.service.impl;

import com.embedded.smartlocker.core.common.ErrorCode;
import com.embedded.smartlocker.core.enums.LogicalStatus;
import com.embedded.smartlocker.core.exception.CustomException;
import com.embedded.smartlocker.modules.locker.dto.request.LockerRequest;
import com.embedded.smartlocker.modules.locker.dto.response.LockerResponse;
import com.embedded.smartlocker.modules.locker.entity.Locker;
import com.embedded.smartlocker.modules.locker.mapper.LockerMapper;
import com.embedded.smartlocker.modules.locker.repository.LockerRepository;
import com.embedded.smartlocker.modules.locker.service.LockerService;
import com.embedded.smartlocker.modules.locker.entity.Station;
import com.embedded.smartlocker.modules.locker.repository.StationRepository;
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
public class LockerServiceImpl implements LockerService {

    LockerRepository lockerRepository;
    StationRepository stationRepository;
    LockerMapper lockerMapper;

    @Override
    @Transactional
    public LockerResponse createLocker(LockerRequest request) {
        Station station = stationRepository.findById(request.stationId())
                .orElseThrow(() -> new CustomException(ErrorCode.STATION_NOT_FOUND));

        if (lockerRepository.existsByStationIdAndBoxNumber(request.stationId(), request.boxNumber())) {
            throw new CustomException(ErrorCode.LOCKER_BOX_NUMBER_ALREADY_EXISTS);
        }

        if (lockerRepository.existsByStationIdAndHardwarePin(request.stationId(), request.hardwarePin())) {
            throw new CustomException(ErrorCode.LOCKER_HARDWARE_PIN_ALREADY_EXISTS);
        }

        Locker locker = lockerMapper.toEntity(request);
        locker.setStation(station);
        // Lưu ý: logicalStatus, physicalDoorStatus và version tự động lấy theo mặc định của Entity

        locker = lockerRepository.save(locker);
        log.info("Created locker '{}' (GPIO: {}) for station: {}", locker.getBoxNumber(), locker.getHardwarePin(), station.getCode());

        return lockerMapper.toResponse(locker);
    }

    @Override
    @Transactional
    public LockerResponse updateLocker(UUID id, LockerRequest request) {
        Locker locker = lockerRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.LOCKER_NOT_FOUND));

        // 1. Nếu Admin muốn chuyển tủ này sang một Trạm khác (Trường hợp hiếm nhưng vẫn phải cover)
        if (!locker.getStation().getId().equals(request.stationId())) {
            Station newStation = stationRepository.findById(request.stationId())
                    .orElseThrow(() -> new CustomException(ErrorCode.STATION_NOT_FOUND));
            locker.setStation(newStation);
        }

        UUID currentStationId = locker.getStation().getId();

        // 2. Check trùng Box Number nếu có sự thay đổi
        if (!locker.getBoxNumber().equals(request.boxNumber()) &&
                lockerRepository.existsByStationIdAndBoxNumber(currentStationId, request.boxNumber())) {
            throw new CustomException(ErrorCode.LOCKER_BOX_NUMBER_ALREADY_EXISTS);
        }

        // 3. Check trùng chân cắm GPIO nếu có sự thay đổi
        if (!locker.getHardwarePin().equals(request.hardwarePin()) &&
                lockerRepository.existsByStationIdAndHardwarePin(currentStationId, request.hardwarePin())) {
            throw new CustomException(ErrorCode.LOCKER_HARDWARE_PIN_ALREADY_EXISTS);
        }

        // 4. Update thông tin (MapStruct sẽ chỉ đổ data của boxNumber và hardwarePin, KHÔNG chạm vào version hay status)
        lockerMapper.updateEntityFromRequest(request, locker);

        // Lưu lại (Spring Data JPA sẽ tự động tăng giá trị của @Version thêm 1)
        locker = lockerRepository.save(locker);
        log.info("Updated locker ID: {}", locker.getId());

        return lockerMapper.toResponse(locker);
    }

    @Override
    public LockerResponse getLockerById(UUID id) {
        return lockerRepository.findById(id)
                .map(lockerMapper::toResponse)
                .orElseThrow(() -> new CustomException(ErrorCode.LOCKER_NOT_FOUND));
    }

    @Override
    public List<LockerResponse> getAllLockers() {
        return lockerRepository.findAll().stream()
                .map(lockerMapper::toResponse)
                .toList();
    }

    @Override
    public List<LockerResponse> getLockersByStationId(UUID stationId) {
        if (!stationRepository.existsById(stationId)) {
            throw new CustomException(ErrorCode.STATION_NOT_FOUND);
        }

        return lockerRepository.findByStationId(stationId).stream()
                .map(lockerMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteLocker(UUID id) {
        Locker locker = lockerRepository.findById(id)
                .orElseThrow(() -> new CustomException(ErrorCode.LOCKER_NOT_FOUND));
        
        if (locker.getLogicalStatus() == LogicalStatus.IN_USE) {
            throw new CustomException(ErrorCode.LOCKER_IN_USE);
        }

        lockerRepository.delete(locker);
        log.info("Soft deleted locker ID: {}", id);
    }
}