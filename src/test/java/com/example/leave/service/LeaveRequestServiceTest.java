package com.example.leave.service;

import com.example.leave.entity.LeaveRequest;
import com.example.leave.entity.LeaveStatus;
import com.example.leave.exception.LeaveRequestValidationException;
import com.example.leave.repository.LeaveRequestRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LeaveRequestServiceTest {

    @Mock
    private LeaveRequestRepository leaveRequestRepository;

    private Authentication authentication;

    private LeaveRequestService leaveRequestService;

    @BeforeEach
    void setUp() {
        leaveRequestService = new LeaveRequestService(leaveRequestRepository);
        authentication = new UsernamePasswordAuthenticationToken("employee1", "password",
                List.of(() -> "ROLE_EMPLOYEE"));
    }

    @Test
    void validSubmissionInitializesPendingAndUsesAuthenticationName() {
        LocalDate startDate = LocalDate.now().plusDays(1);
        LocalDate endDate = startDate.plusDays(2);
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        LeaveRequest result = leaveRequestService.submitLeaveRequest(
                authentication, startDate, endDate, "  Family appointment  ");

        ArgumentCaptor<LeaveRequest> captor = ArgumentCaptor.forClass(LeaveRequest.class);
        verify(leaveRequestRepository).save(captor.capture());
        LeaveRequest saved = captor.getValue();

        assertEquals("employee1", saved.getEmployeeUsername());
        assertEquals(LeaveStatus.PENDING, saved.getStatus());
        assertEquals("Family appointment", saved.getReason());
        assertEquals(saved, result);
    }

    @Test
    void missingReasonIsRejected() {
        assertThrows(LeaveRequestValidationException.class, () ->
                leaveRequestService.submitLeaveRequest(authentication,
                        LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), null));
        verifyNoInteractions(leaveRequestRepository);
    }

    @Test
    void blankReasonIsRejectedAfterTrim() {
        assertThrows(LeaveRequestValidationException.class, () ->
                leaveRequestService.submitLeaveRequest(authentication,
                        LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), "   \t  "));
        verifyNoInteractions(leaveRequestRepository);
    }

    @Test
    void missingStartDateIsRejected() {
        assertThrows(LeaveRequestValidationException.class, () ->
                leaveRequestService.submitLeaveRequest(authentication,
                        null, LocalDate.now().plusDays(2), "Family appointment"));
    }

    @Test
    void missingEndDateIsRejected() {
        assertThrows(LeaveRequestValidationException.class, () ->
                leaveRequestService.submitLeaveRequest(authentication,
                        LocalDate.now().plusDays(1), null, "Family appointment"));
    }

    @Test
    void pastDatesAreRejected() {
        assertThrows(LeaveRequestValidationException.class, () ->
                leaveRequestService.submitLeaveRequest(authentication,
                        LocalDate.now().minusDays(1), LocalDate.now().plusDays(1), "Appointment"));
    }

    @Test
    void endBeforeStartIsRejected() {
        LocalDate startDate = LocalDate.now().plusDays(3);
        assertThrows(LeaveRequestValidationException.class, () ->
                leaveRequestService.submitLeaveRequest(authentication,
                        startDate, startDate.minusDays(1), "Appointment"));
    }

    @Test
    void nullAuthenticationIsRejected() {
        assertThrows(LeaveRequestValidationException.class, () ->
                leaveRequestService.submitLeaveRequest(null,
                        LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), "Appointment"));
        verifyNoInteractions(leaveRequestRepository);
    }

    @Test
    void unauthenticatedAuthenticationIsRejected() {
        Authentication anonymous = new UsernamePasswordAuthenticationToken("employee1", "password");
        assertThrows(LeaveRequestValidationException.class, () ->
                leaveRequestService.submitLeaveRequest(anonymous,
                        LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), "Appointment"));
        verifyNoInteractions(leaveRequestRepository);
    }

    @Test
    void blankAuthenticationNameIsRejected() {
        Authentication blankName = new UsernamePasswordAuthenticationToken("   ", "password",
                List.of(() -> "ROLE_EMPLOYEE"));
        assertThrows(LeaveRequestValidationException.class, () ->
                leaveRequestService.submitLeaveRequest(blankName,
                        LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), "Appointment"));
        verifyNoInteractions(leaveRequestRepository);
    }

    @Test
    void ownRequestsUseAuthenticationUsernameForRepositoryQuery() {
        LeaveRequest ownRequest = new LeaveRequest(
                "employee1", LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), "Appointment");
        when(leaveRequestRepository.findByEmployeeUsername("employee1"))
                .thenReturn(List.of(ownRequest));

        List<LeaveRequest> result = leaveRequestService.findOwnLeaveRequests(authentication);

        verify(leaveRequestRepository).findByEmployeeUsername("employee1");
        assertEquals(List.of(ownRequest), result);
    }

    @Test
    void employeeACannotReceiveEmployeeBRepositoryResults() {
        Authentication employeeA = new UsernamePasswordAuthenticationToken("employeeA", "password",
                List.of(() -> "ROLE_EMPLOYEE"));
        LeaveRequest employeeARequest = new LeaveRequest("employeeA",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), "A request");
        when(leaveRequestRepository.findByEmployeeUsername("employeeA"))
                .thenReturn(List.of(employeeARequest));

        List<LeaveRequest> result = leaveRequestService.findOwnLeaveRequests(employeeA);

        verify(leaveRequestRepository).findByEmployeeUsername("employeeA");
        assertEquals(List.of(employeeARequest), result);
        org.assertj.core.api.Assertions.assertThat(result)
                .allMatch(request -> "employeeA".equals(request.getEmployeeUsername()));
    }

    @Test
    void employeeBUsesOnlyEmployeeBRepositoryQuery() {
        Authentication employeeB = new UsernamePasswordAuthenticationToken("employeeB", "password",
                List.of(() -> "ROLE_EMPLOYEE"));
        LeaveRequest employeeBRequest = new LeaveRequest("employeeB",
                LocalDate.now().plusDays(3), LocalDate.now().plusDays(4), "B request");
        when(leaveRequestRepository.findByEmployeeUsername("employeeB"))
                .thenReturn(List.of(employeeBRequest));

        List<LeaveRequest> result = leaveRequestService.findOwnLeaveRequests(employeeB);

        verify(leaveRequestRepository).findByEmployeeUsername("employeeB");
        assertEquals(List.of(employeeBRequest), result);
    }

    @Test
    void unexpectedPersistenceFailureIsPropagatedForControlledHandling() {
        when(leaveRequestRepository.save(any(LeaveRequest.class)))
                .thenThrow(new DataIntegrityViolationException("database failure"));

        assertThrows(DataIntegrityViolationException.class, () ->
                leaveRequestService.submitLeaveRequest(authentication,
                        LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), "Appointment"));
    }
}
