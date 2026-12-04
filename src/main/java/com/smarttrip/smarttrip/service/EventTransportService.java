
package com.smarttrip.smarttrip.service;

import com.smarttrip.smarttrip.dto.response.EventTransportResponse;
import com.smarttrip.smarttrip.exception.ResourceNotFoundException;
import com.smarttrip.smarttrip.repository.EventBusRepository;
import com.smarttrip.smarttrip.repository.EventParticipantRepository;
import com.smarttrip.smarttrip.repository.SchoolEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class EventTransportService {

    private final SchoolEventRepository eventRepository;
    private final EventBusRepository busRepository;
    private final EventParticipantRepository participantRepository;

    public EventTransportService(
            SchoolEventRepository eventRepository,
            EventBusRepository busRepository,
            EventParticipantRepository participantRepository
    ) {
        this.eventRepository = eventRepository;
        this.busRepository = busRepository;
        this.participantRepository = participantRepository;
    }

    public EventTransportResponse getTransport(
            Long schoolId,
            Long eventId
    ) {

        // בדיקה שהאירוע קיים ושייך לבית הספר
        eventRepository
                .findByIdAndSchool_Id(eventId, schoolId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "האירוע לא נמצא"
                        )
                );

        // מספר המשתתפים הכולל
        long totalParticipants = safeValue(
                participantRepository.sumTotalParticipants(
                        schoolId, eventId
                )
        );

        // מספר האוטובוסים
        long busCount =
                busRepository.countBySchool_IdAndEvent_Id(
                        schoolId, eventId
                );

        // קיבולת כלל האוטובוסים
        long totalCapacity = safeValue(
                busRepository.sumTotalCapacity(
                        schoolId, eventId
                )
        );

        // קיבולת האוטובוסים המאושרים
        long confirmedCapacity = safeValue(
                busRepository.sumConfirmedCapacity(
                        schoolId, eventId
                )
        );

        // מספר הנוסעים המשובצים
        long assignedPassengers = safeValue(
                busRepository.sumAssignedPassengers(
                        schoolId, eventId
                )
        );

        // מספר המקומות הפנויים
        long availableSeats =
                totalCapacity - assignedPassengers;

        // החזרת הנתונים לממשק המשתמש
        return new EventTransportResponse(
                eventId,
                totalParticipants,
                busCount,
                totalCapacity,
                confirmedCapacity,
                assignedPassengers,
                availableSeats
        );
    }

    // טיפול בתוצאות NULL מבסיס הנתונים
    private long safeValue(Number value) {
        return value == null ? 0L : value.longValue();
    }
}
