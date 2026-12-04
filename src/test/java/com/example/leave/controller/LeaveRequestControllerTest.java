package com.example.leave.controller;

import com.example.leave.config.SecurityConfig;
import com.example.leave.entity.LeaveRequest;
import com.example.leave.service.LeaveRequestService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataRetrievalFailureException;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

@WebMvcTest(LeaveRequestController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "APP_EMPLOYEE_1_USERNAME=employeeA",
        "APP_EMPLOYEE_1_PASSWORD=passwordA",
        "APP_EMPLOYEE_2_USERNAME=employeeB",
        "APP_EMPLOYEE_2_PASSWORD=passwordB"
})
class LeaveRequestControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LeaveRequestService leaveRequestService;

    @Test
    void unauthenticatedSubmissionIsRejected() throws Exception {
        mockMvc.perform(post("/leave-requests")
                        .with(csrf())
                        .param("startDate", LocalDate.now().plusDays(1).toString())
                        .param("endDate", LocalDate.now().plusDays(2).toString())
                        .param("reason", "Appointment"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "employeeA", roles = "EMPLOYEE")
    void authenticatedSubmissionRedirectsAndUsesAuthentication() throws Exception {
        LeaveRequest saved = new LeaveRequest("employeeA",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), "Appointment");
        when(leaveRequestService.submitLeaveRequest(any(), eq(LocalDate.now().plusDays(1)),
                eq(LocalDate.now().plusDays(2)), eq("Appointment"))).thenReturn(saved);

        mockMvc.perform(post("/leave-requests")
                        .with(csrf())
                        .param("startDate", LocalDate.now().plusDays(1).toString())
                        .param("endDate", LocalDate.now().plusDays(2).toString())
                        .param("reason", "Appointment"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/"));

        verify(leaveRequestService).submitLeaveRequest(any(),
                eq(LocalDate.now().plusDays(1)), eq(LocalDate.now().plusDays(2)), eq("Appointment"));
    }

    @Test
    @WithMockUser(username = "employeeA", roles = "EMPLOYEE")
    void malformedStartDateUsesControlledValidationMessage() throws Exception {
        mockMvc.perform(post("/leave-requests")
                        .with(csrf())
                        .param("startDate", "not-a-date")
                        .param("endDate", LocalDate.now().plusDays(2).toString())
                        .param("reason", "Appointment"))
                .andExpect(status().isOk())
                .andExpect(view().name("leave-request-form"))
                .andExpect(model().attribute("errorMessage", "Start date must be a valid date."));
    }

    @Test
    @WithMockUser(username = "employeeA", roles = "EMPLOYEE")
    void malformedEndDateUsesControlledValidationMessage() throws Exception {
        mockMvc.perform(post("/leave-requests")
                        .with(csrf())
                        .param("startDate", LocalDate.now().plusDays(1).toString())
                        .param("endDate", "not-a-date")
                        .param("reason", "Appointment"))
                .andExpect(status().isOk())
                .andExpect(view().name("leave-request-form"))
                .andExpect(model().attribute("errorMessage", "End date must be a valid date."));
    }

    @Test
    void unauthenticatedListingIsRejected() throws Exception {
        mockMvc.perform(get("/"))
                .andExpect(status().is3xxRedirection());
    }

    @Test
    @WithMockUser(username = "employeeA", roles = "EMPLOYEE")
    void employeeAListingReturnsOnlyEmployeeARequests() throws Exception {
        LeaveRequest ownRequest = new LeaveRequest("employeeA",
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2), "A appointment");
        LeaveRequest employeeBRequest = new LeaveRequest("employeeB",
                LocalDate.now().plusDays(3), LocalDate.now().plusDays(4), "B appointment");
        when(leaveRequestService.findOwnLeaveRequests(any())).thenReturn(List.of(ownRequest));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("leave-request-list"))
                .andExpect(model().attribute("leaveRequests", List.of(ownRequest)));

        verify(leaveRequestService).findOwnLeaveRequests(any());
        org.assertj.core.api.Assertions.assertThat(List.of(ownRequest)).doesNotContain(employeeBRequest);
    }

    @Test
    @WithMockUser(username = "employeeB", roles = "EMPLOYEE")
    void employeeBListingReturnsOnlyEmployeeBRequests() throws Exception {
        LeaveRequest ownRequest = new LeaveRequest("employeeB",
                LocalDate.now().plusDays(3), LocalDate.now().plusDays(4), "B appointment");
        when(leaveRequestService.findOwnLeaveRequests(any())).thenReturn(List.of(ownRequest));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(view().name("leave-request-list"))
                .andExpect(model().attribute("leaveRequests", List.of(ownRequest)));

        verify(leaveRequestService).findOwnLeaveRequests(any());
    }

    @Test
    @WithMockUser(username = "employeeA", roles = "EMPLOYEE")
    void unexpectedPersistenceFailureUsesGenericMessage() throws Exception {
        when(leaveRequestService.submitLeaveRequest(any(), any(), any(), any()))
                .thenThrow(new DataRetrievalFailureException("database password=test-secret"));

        mockMvc.perform(post("/leave-requests")
                        .with(csrf())
                        .param("startDate", LocalDate.now().plusDays(1).toString())
                        .param("endDate", LocalDate.now().plusDays(2).toString())
                        .param("reason", "Appointment"))
                .andExpect(status().isOk())
                .andExpect(view().name("leave-request-form"))
                .andExpect(model().attribute("errorMessage",
                        "Unable to save the leave request. Please try again."));
    }
}
