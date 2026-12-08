package com.rupiksha.backend.api;

import com.rupiksha.backend.api.dto.BbpsDtos;
import com.rupiksha.backend.security.JwtPrincipal;
import com.rupiksha.backend.service.BbpsService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Slf4j
@RestController
@RequestMapping("/api/v1/bbps")
@RequiredArgsConstructor
public class BbpsController {

    private final BbpsService bbpsService;

    /**
     * Retrieves active mobile prepaid operators and telecom circles.
     */
    @GetMapping("/operators")
    public List<BbpsDtos.OperatorInfo> getOperators() {
        return bbpsService.getMobilePrepaidOperators();
    }

    /**
     * Retrieves recharge plans for specified operator billerId and circle.
     */
    @GetMapping("/plans")
    public List<BbpsDtos.PlanInfo> getPlans(
            @RequestParam String billerId,
            @RequestParam(required = false) String circle
    ) {
        return bbpsService.getRechargePlans(billerId, circle);
    }

    /**
     * Inspects BillAvenue MDM Biller Info for any biller ID (Section 11.0).
     */
    @GetMapping("/biller-info/{billerId}")
    public ResponseEntity<Object> getBillerInfo(@PathVariable String billerId) {
        Object info = bbpsService.getBillerInfo(billerId);
        return ResponseEntity.ok(info != null ? info : Map.of("message", "No MDM info available"));
    }

    /**
     * Executes server-authoritative Mobile Prepaid Recharge with wallet debit,
     * BillAvenue integration, and idempotent failure refund.
     */
    @PostMapping("/recharge")
    public ResponseEntity<BbpsDtos.RechargeResponse> recharge(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKeyHeader,
            @Valid @RequestBody BbpsDtos.RechargeRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());

        // Respect header idempotency key if body idempotencyKey is not provided
        if ((request.getIdempotencyKey() == null || request.getIdempotencyKey().isBlank())
                && idempotencyKeyHeader != null && !idempotencyKeyHeader.isBlank()) {
            request.setIdempotencyKey(idempotencyKeyHeader.trim());
        }

        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.RechargeResponse response = bbpsService.recharge(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }

    /**
     * Status of a BBPS transaction.
     */
    @GetMapping("/status/{txnId}")
    public ResponseEntity<BbpsDtos.RechargeResponse> status(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable String txnId
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());
        BbpsDtos.RechargeResponse response = bbpsService.checkStatus(userId, txnId);
        return ResponseEntity.ok(response);
    }

    /**
     * Manual reconciliation of pending transaction against BillAvenue status API.
     */
    @PostMapping("/reconcile/{txnId}")
    public ResponseEntity<BbpsDtos.RechargeResponse> reconcile(
            @AuthenticationPrincipal JwtPrincipal principal,
            @PathVariable String txnId
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());
        BbpsDtos.RechargeResponse response = bbpsService.reconcile(userId, txnId);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves electricity billers / DISCOMs, optionally filtered by state.
     */
    @GetMapping("/electricity/billers")
    public List<BbpsDtos.ElectricityBillerInfo> getElectricityBillers(
            @RequestParam(required = false) String state
    ) {
        return bbpsService.getElectricityBillers(state);
    }

    /**
     * Fetches real bill details from BillAvenue CU for specified electricity DISCOM.
     */
    @PostMapping("/electricity/fetch")
    public ResponseEntity<BbpsDtos.BillFetchResult> fetchElectricityBill(
            @AuthenticationPrincipal JwtPrincipal principal,
            @Valid @RequestBody BbpsDtos.ElectricityFetchRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());
        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.BillFetchResult response = bbpsService.fetchElectricityBill(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }

    /**
     * Executes server-authoritative Electricity Bill Payment with wallet debit,
     * BillAvenue integration, fetchRequestId binding, and idempotent failure refund.
     */
    @PostMapping("/electricity/pay")
    public ResponseEntity<BbpsDtos.ElectricityPayResponse> payElectricityBill(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKeyHeader,
            @Valid @RequestBody BbpsDtos.ElectricityPayRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());

        // Respect header idempotency key if body idempotencyKey is not provided
        if ((request.getIdempotencyKey() == null || request.getIdempotencyKey().isBlank())
                && idempotencyKeyHeader != null && !idempotencyKeyHeader.isBlank()) {
            request.setIdempotencyKey(idempotencyKeyHeader.trim());
        }

        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.ElectricityPayResponse response = bbpsService.payElectricityBill(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves loan lenders & NBFCs, optionally filtered by search query.
     */
    @GetMapping("/loan/billers")
    public List<BbpsDtos.LoanBillerInfo> getLoanBillers(
            @RequestParam(required = false) String search
    ) {
        return bbpsService.getLoanBillers(search);
    }

    /**
     * Fetches real loan details from BillAvenue CU or validates loan account for specified lender.
     */
    @PostMapping("/loan/fetch")
    public ResponseEntity<BbpsDtos.BillFetchResult> fetchLoanBill(
            @AuthenticationPrincipal JwtPrincipal principal,
            @Valid @RequestBody BbpsDtos.LoanFetchRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());
        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.BillFetchResult response = bbpsService.fetchLoanBill(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }

    /**
     * Executes server-authoritative Loan Repayment with wallet debit,
     * BillAvenue integration, fetchRequestId binding, and idempotent failure refund.
     */
    @PostMapping("/loan/pay")
    public ResponseEntity<BbpsDtos.LoanPayResponse> payLoan(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKeyHeader,
            @Valid @RequestBody BbpsDtos.LoanPayRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());

        // Respect header idempotency key if body idempotencyKey is not provided
        if ((request.getIdempotencyKey() == null || request.getIdempotencyKey().isBlank())
                && idempotencyKeyHeader != null && !idempotencyKeyHeader.isBlank()) {
            request.setIdempotencyKey(idempotencyKeyHeader.trim());
        }

        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.LoanPayResponse response = bbpsService.payLoan(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves Credit Card billers / issuers, optionally filtered by search query.
     */
    @GetMapping("/credit-card/billers")
    public List<BbpsDtos.CreditCardBillerInfo> getCreditCardBillers(
            @RequestParam(required = false) String search
    ) {
        return bbpsService.getCreditCardBillers(search);
    }

    /**
     * Fetches real credit card bill details from BillAvenue CU.
     */
    @PostMapping("/credit-card/fetch")
    public ResponseEntity<BbpsDtos.BillFetchResult> fetchCreditCardBill(
            @AuthenticationPrincipal JwtPrincipal principal,
            @Valid @RequestBody BbpsDtos.CreditCardFetchRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());
        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.BillFetchResult response = bbpsService.fetchCreditCardBill(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }

    /**
     * Executes server-authoritative Credit Card Bill Payment with wallet debit,
     * BillAvenue integration, fetchRequestId binding, and idempotent failure refund.
     */
    @PostMapping("/credit-card/pay")
    public ResponseEntity<BbpsDtos.CreditCardPayResponse> payCreditCardBill(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKeyHeader,
            @Valid @RequestBody BbpsDtos.CreditCardPayRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());

        // Respect header idempotency key if body idempotencyKey is not provided
        if ((request.getIdempotencyKey() == null || request.getIdempotencyKey().isBlank())
                && idempotencyKeyHeader != null && !idempotencyKeyHeader.isBlank()) {
            request.setIdempotencyKey(idempotencyKeyHeader.trim());
        }

        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.CreditCardPayResponse response = bbpsService.payCreditCardBill(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }

    /**
     * Retrieves NETC FASTag billers / issuers, optionally filtered by search query.
     */
    @GetMapping("/fastag/billers")
    public List<BbpsDtos.FastagBillerInfo> getFastagBillers(
            @RequestParam(required = false) String search
    ) {
        return bbpsService.getFastagBillers(search);
    }

    /**
     * Fetches real FASTag balance and bill details from BillAvenue CU.
     */
    @PostMapping("/fastag/fetch")
    public ResponseEntity<BbpsDtos.BillFetchResult> fetchFastagBill(
            @AuthenticationPrincipal JwtPrincipal principal,
            @Valid @RequestBody BbpsDtos.FastagFetchRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());
        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.BillFetchResult response = bbpsService.fetchFastagBill(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }

    /**
     * Executes server-authoritative FASTag Bill Payment / Recharge with wallet debit,
     * BillAvenue integration, fetchRequestId binding, and idempotent failure refund.
     */
    @PostMapping("/fastag/pay")
    public ResponseEntity<BbpsDtos.FastagPayResponse> payFastagBill(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKeyHeader,
            @Valid @RequestBody BbpsDtos.FastagPayRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());

        // Respect header idempotency key if body idempotencyKey is not provided
        if ((request.getIdempotencyKey() == null || request.getIdempotencyKey().isBlank())
                && idempotencyKeyHeader != null && !idempotencyKeyHeader.isBlank()) {
            request.setIdempotencyKey(idempotencyKeyHeader.trim());
        }

        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.FastagPayResponse response = bbpsService.payFastagBill(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }

    /**
     * Agent Collection Billers Catalogue with optional search.
     */
    @GetMapping("/agent-collection/billers")
    public List<BbpsDtos.AgentCollectionBillerInfo> getAgentCollectionBillers(
            @RequestParam(required = false) String search
    ) {
        return bbpsService.getAgentCollectionBillers(search);
    }

    /**
     * Fetches real Agent Collection account details or dues from BillAvenue CU.
     */
    @PostMapping("/agent-collection/fetch")
    public ResponseEntity<BbpsDtos.BillFetchResult> fetchAgentCollectionBill(
            @AuthenticationPrincipal JwtPrincipal principal,
            @Valid @RequestBody BbpsDtos.AgentCollectionFetchRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());
        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.BillFetchResult response = bbpsService.fetchAgentCollectionBill(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }

    /**
     * Executes server-authoritative Agent Collection deposit payment with wallet debit,
     * BillAvenue integration, fetchRequestId binding, and idempotent failure refund.
     */
    @PostMapping("/agent-collection/pay")
    public ResponseEntity<BbpsDtos.AgentCollectionPayResponse> payAgentCollectionBill(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestHeader(value = "X-Idempotency-Key", required = false) String idempotencyKeyHeader,
            @Valid @RequestBody BbpsDtos.AgentCollectionPayRequest request,
            HttpServletRequest servletRequest
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        UUID userId = UUID.fromString(principal.userId());

        // Respect header idempotency key if body idempotencyKey is not provided
        if ((request.getIdempotencyKey() == null || request.getIdempotencyKey().isBlank())
                && idempotencyKeyHeader != null && !idempotencyKeyHeader.isBlank()) {
            request.setIdempotencyKey(idempotencyKeyHeader.trim());
        }

        String clientIp = resolveClientIp(servletRequest);
        BbpsDtos.AgentCollectionPayResponse response = bbpsService.payAgentCollectionBill(userId, request, clientIp);
        return ResponseEntity.ok(response);
    }


    /**
     * Dedicated BBPS Transaction History with pagination, filters, and summary metrics.
     */
    @GetMapping("/history")
    public ResponseEntity<BbpsDtos.HistoryResponse> getHistory(
            @AuthenticationPrincipal JwtPrincipal principal,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "15") int size
    ) {
        if (principal == null) {
            throw new IllegalArgumentException("Unauthorized");
        }
        boolean isAdmin = principal.roles() != null && principal.roles().stream()
                .anyMatch(r -> "ADMIN".equalsIgnoreCase(r) || "ROLE_ADMIN".equalsIgnoreCase(r));
        UUID userId = isAdmin ? null : UUID.fromString(principal.userId());
        Pageable pageable = PageRequest.of(page, Math.min(size, 100), Sort.by(Sort.Direction.DESC, "createdAt"));
        BbpsDtos.HistoryResponse response = bbpsService.getHistory(userId, category, status, search, startDate, endDate, pageable);
        return ResponseEntity.ok(response);
    }

    /**
     * BillAvenue push notification/refund callback endpoint.
     */
    @PostMapping("/callback")
    public ResponseEntity<Map<String, Object>> handleCallback(
            @RequestHeader(value = "X-Callback-Key", required = false) String callbackKey,
            @RequestBody(required = false) String body) {
        if (body == null || body.isBlank()) {
            return ResponseEntity.badRequest().body(Map.of("status", "FAILED", "message", "Empty callback payload"));
        }
        log.info("Received BillAvenue callback payload (size={})", body.length());
        bbpsService.handlePushNotification(body);
        return ResponseEntity.ok(Map.of("status", "SUCCESS", "message", "Callback received"));
    }

    private String resolveClientIp(HttpServletRequest request) {
        if (request == null) return "127.0.0.1";
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("Proxy-Client-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("WL-Proxy-Client-IP");
        }
        if (ip == null || ip.isBlank() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        if (ip != null && ip.contains(",")) {
            ip = ip.split(",")[0].trim();
        }
        return ip != null && !ip.isBlank() ? ip : "127.0.0.1";
    }
}
