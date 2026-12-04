
package com.smarttrip.smarttrip.service;

import com.smarttrip.smarttrip.dto.response.EventBudgetResponse;
import com.smarttrip.smarttrip.entity.SchoolEvent;
import com.smarttrip.smarttrip.exception.ResourceNotFoundException;
import com.smarttrip.smarttrip.repository.EventExpenseRepository;
import com.smarttrip.smarttrip.repository.PaymentRepository;
import com.smarttrip.smarttrip.repository.SchoolEventRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
@Transactional(readOnly = true)
public class EventBudgetService {

    private final SchoolEventRepository eventRepository;
    private final EventExpenseRepository expenseRepository;
    private final PaymentRepository paymentRepository;

    public EventBudgetService(
            SchoolEventRepository eventRepository,
            EventExpenseRepository expenseRepository,
            PaymentRepository paymentRepository
    ) {
        this.eventRepository = eventRepository;
        this.expenseRepository = expenseRepository;
        this.paymentRepository = paymentRepository;
    }

    public EventBudgetResponse getBudget(
            Long schoolId,
            Long eventId
    ) {

        SchoolEvent event = eventRepository
                .findByIdAndSchool_Id(eventId, schoolId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "האירוע לא נמצא"
                        )
                );

        BigDecimal approvedBudget =
                event.getApprovedBudget();

        BigDecimal approvedExpenses =
                expenseRepository.sumApprovedEventExpenses(
                        schoolId, eventId
                );

        BigDecimal paidAmount =
                paymentRepository.sumPaidByEvent(
                        schoolId, eventId
                );

        if (approvedExpenses == null) {
            approvedExpenses = BigDecimal.ZERO;
        }

        if (paidAmount == null) {
            paidAmount = BigDecimal.ZERO;
        }

        BigDecimal remainingToPay =
                approvedExpenses.subtract(paidAmount);

        BigDecimal availableBudget =
                approvedBudget.subtract(approvedExpenses);

        return new EventBudgetResponse(
                eventId,
                approvedBudget,
                approvedExpenses,
                paidAmount,
                remainingToPay,
                availableBudget
        );
    }
}
