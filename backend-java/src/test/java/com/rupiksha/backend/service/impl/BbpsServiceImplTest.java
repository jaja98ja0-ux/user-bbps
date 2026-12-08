package com.rupiksha.backend.service.impl;

import com.rupiksha.backend.api.dto.BbpsDtos;
import com.rupiksha.backend.domain.*;
import com.rupiksha.backend.integration.bbps.BillAvenueClient;
import com.rupiksha.backend.integration.bbps.BillAvenueTimeoutException;
import com.rupiksha.backend.integration.bbps.dto.BillAvenueDtos;
import com.rupiksha.backend.repository.BbpsTransactionRepository;
import com.rupiksha.backend.repository.TxnRepository;
import com.rupiksha.backend.repository.UserRepository;
import com.rupiksha.backend.repository.UserServiceRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BbpsServiceImplTest {

    @Mock
    private BillAvenueClient billAvenueClient;

    @Mock
    private BbpsTransactionRepository bbpsTransactionRepository;

    @Mock
    private TxnRepository txnRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserServiceRepository userServiceRepository;

    @org.mockito.Spy
    private com.rupiksha.backend.integration.bbps.ElectricityBillerRegistry electricityBillerRegistry =
            new com.rupiksha.backend.integration.bbps.ElectricityBillerRegistry();

    @org.mockito.Spy
    private com.rupiksha.backend.integration.bbps.LoanBillerRegistry loanBillerRegistry =
            new com.rupiksha.backend.integration.bbps.LoanBillerRegistry();

    @org.mockito.Spy
    private com.rupiksha.backend.integration.bbps.CreditCardBillerRegistry creditCardBillerRegistry =
            new com.rupiksha.backend.integration.bbps.CreditCardBillerRegistry();

    @org.mockito.Spy
    private com.rupiksha.backend.integration.bbps.AgentCollectionBillerRegistry agentCollectionBillerRegistry =
            new com.rupiksha.backend.integration.bbps.AgentCollectionBillerRegistry();

    @org.mockito.Spy
    private com.rupiksha.backend.integration.bbps.FastagBillerRegistry fastagBillerRegistry =
            new com.rupiksha.backend.integration.bbps.FastagBillerRegistry();

    @org.mockito.Spy
    private com.fasterxml.jackson.databind.ObjectMapper objectMapper =
            new com.fasterxml.jackson.databind.ObjectMapper();

    @InjectMocks
    private BbpsServiceImpl bbpsService;

    private UUID userId;
    private User testUser;
    private BbpsDtos.RechargeRequest validRequest;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        testUser = new User();
        testUser.setId(userId);
        testUser.setMobile("9876543210");
        testUser.setFullName("Test Retailer");

        validRequest = new BbpsDtos.RechargeRequest();
        validRequest.setMobileNumber("9876543210");
        validRequest.setBillerId("BILAVAIRTEL001");
        validRequest.setCircle("Bihar & Jharkhand");
        validRequest.setAmount(new BigDecimal("299.00"));
        validRequest.setIdempotencyKey("IDEM-TEST-123");
    }

    @Test
    @DisplayName("Successful Mobile Prepaid Recharge with provider confirmation")
    void testSuccessfulRecharge() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty()); // default enabled
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        // Provider response: 000 Successful
        BillAvenueDtos.BillPayResponse payResp = new BillAvenueDtos.BillPayResponse();
        payResp.setResponseCode("000");
        payResp.setResponseReason("Successful");
        payResp.setTxnRefId("CC013194BAAE00044817");
        payResp.setApprovalRefNumber("AB123456");

        when(billAvenueClient.payBillXml(any())).thenReturn(payResp);

        BbpsDtos.RechargeResponse result = bbpsService.recharge(userId, validRequest, "127.0.0.1");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("SUCCESS", result.getStatus());
        assertEquals("CC013194BAAE00044817", result.getProviderTxnId());
        assertEquals("AB123456", result.getApprovalRefNo());
    }

    @Test
    @DisplayName("Jio recharge resolves to 14-char billerId and excludes Location input parameter")
    void testJioRechargeParameters() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        BillAvenueDtos.BillPayResponse payResp = new BillAvenueDtos.BillPayResponse();
        payResp.setResponseCode("000");
        payResp.setResponseReason("Successful");
        payResp.setTxnRefId("CC015062BAAE00071903");
        payResp.setApprovalRefNumber("AB123456");

        org.mockito.ArgumentCaptor<BillAvenueDtos.BillPayXmlRequest> captor =
                org.mockito.ArgumentCaptor.forClass(BillAvenueDtos.BillPayXmlRequest.class);
        when(billAvenueClient.payBillXml(captor.capture())).thenReturn(payResp);

        BbpsDtos.RechargeRequest jioRequest = new BbpsDtos.RechargeRequest();
        jioRequest.setBillerId("JIO");
        jioRequest.setMobileNumber("8459824211");
        jioRequest.setAmount(new BigDecimal("198.00"));
        jioRequest.setCircle("Maharashtra & Goa");
        jioRequest.setIdempotencyKey("JIO-TEST-198");

        BbpsDtos.RechargeResponse result = bbpsService.recharge(userId, jioRequest, "103.108.7.127");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("SUCCESS", result.getStatus());

        BillAvenueDtos.BillPayXmlRequest captured = captor.getValue();
        assertEquals("BILAVJIO000001", captured.getBillerId(), "Jio billerId must resolve to BILAVJIO000001");
        assertEquals(19800L, captured.getAmountPaise(), "Amount in paise must be 19800");
        // Verify input params contains Mobile Number and NOT Location
        assertNotNull(captured.getInputParams());
        boolean hasLocation = captured.getInputParams().stream().anyMatch(p -> "Location".equalsIgnoreCase(p.getParamName()));
        assertFalse(hasLocation, "Jio must NOT have Location param to prevent Code 202 error");
        boolean hasMobile = captured.getInputParams().stream().anyMatch(p -> "Mobile Number".equalsIgnoreCase(p.getParamName()) && "8459824211".equals(p.getParamValue()));
        assertTrue(hasMobile, "Jio must have Mobile Number param");
    }

    @Test
    @DisplayName("Confirmed provider failure records FAILED transaction")
    void testProviderFailureMarksFailed() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        // Provider returns error code E031
        BillAvenueDtos.BillPayResponse failResp = new BillAvenueDtos.BillPayResponse();
        failResp.setResponseCode("001");
        failResp.setResponseReason("Failure");
        BillAvenueDtos.ErrorInfo err = new BillAvenueDtos.ErrorInfo();
        err.setErrorCode("E031");
        err.setErrorMessage("Invalid subscriber or operator down");
        failResp.setErrorInfo(List.of(err));

        when(billAvenueClient.payBillXml(any())).thenReturn(failResp);

        BbpsDtos.RechargeResponse result = bbpsService.recharge(userId, validRequest, "127.0.0.1");

        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertEquals("FAILED", result.getStatus());
        assertTrue(result.getMessage().contains("Invalid subscriber"));
    }

    @Test
    @DisplayName("Provider timeout keeps transaction PENDING")
    void testProviderTimeoutKeepsPending() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        // Provider times out
        when(billAvenueClient.payBillXml(any())).thenThrow(new BillAvenueTimeoutException("Read timed out", new RuntimeException()));

        BbpsDtos.RechargeResponse result = bbpsService.recharge(userId, validRequest, "127.0.0.1");

        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertEquals("PENDING", result.getStatus());
    }

    @Test
    @DisplayName("Idempotency key duplicate returns existing transaction without second provider call")
    void testIdempotencyDuplicateHandling() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BbpsTransaction existing = new BbpsTransaction();
        existing.setId(UUID.randomUUID());
        existing.setMerchantRefNo("BBPS-MP-EXISTING");
        existing.setProviderTxnId("CC019999");
        existing.setStatus("SUCCESS");
        existing.setAmount(new BigDecimal("299.00"));
        existing.setMobileNumber("9876543210");
        existing.setBillerName("Airtel");
        existing.setCreatedAt(Instant.now());

        when(bbpsTransactionRepository.findByIdempotencyKey("IDEM-TEST-123")).thenReturn(Optional.of(existing));

        BbpsDtos.RechargeResponse result = bbpsService.recharge(userId, validRequest, "127.0.0.1");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("SUCCESS", result.getStatus());
        assertEquals("CC019999", result.getProviderTxnId());

        verify(billAvenueClient, never()).payBillXml(any());
    }

    @Test
    @DisplayName("Electricity DISCOM catalogue is accessible and filters by state")
    void testElectricityBillerList() {
        List<BbpsDtos.ElectricityBillerInfo> allBillers = bbpsService.getElectricityBillers(null);
        assertNotNull(allBillers);
        assertTrue(allBillers.size() >= 30, "Should have 30+ DISCOMs configured");

        List<BbpsDtos.ElectricityBillerInfo> mhBillers = bbpsService.getElectricityBillers("Maharashtra");
        assertNotNull(mhBillers);
        assertFalse(mhBillers.isEmpty());
        assertTrue(mhBillers.stream().anyMatch(b -> b.getBillerId().equals("MSED00000MAH01")));
        assertTrue(mhBillers.stream().allMatch(b -> "Maharashtra".equalsIgnoreCase(b.getState())));
    }

    @Test
    @DisplayName("Fetch electricity bill succeeds and extracts bill amount and customer details")
    void testElectricityFetchBillSuccess() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BillAvenueDtos.BillFetchResponse fetchResponse = new BillAvenueDtos.BillFetchResponse();
        fetchResponse.setResponseCode("000");
        fetchResponse.setFetchRequestId("REQ-FETCH-998877");
        fetchResponse.setBillAmountPaise(157700L); // ₹1,577.00
        fetchResponse.setCustomerName("Ramesh Agrawal");
        fetchResponse.setBillNumber("BILL-2026-9088");
        fetchResponse.setBillDate("2026-10-10");
        fetchResponse.setDueDate("2026-10-25");
        fetchResponse.setBillPeriod("Monthly");

        when(billAvenueClient.fetchBill(any(), any(), any(), any())).thenReturn(fetchResponse);

        BbpsDtos.ElectricityFetchRequest request = new BbpsDtos.ElectricityFetchRequest();
        request.setBillerId("MSED00000MAH01");
        request.setCustomerMobile("9892506507");
        request.setCustomerParams(java.util.Map.of(
                "Consumer Number", "053000020111",
                "Billing Unit (BU)", "4102"
        ));

        BbpsDtos.BillFetchResult result = bbpsService.fetchElectricityBill(userId, request, "127.0.0.1");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("053000020111", result.getConsumerNumber());
        assertEquals("Ramesh Agrawal", result.getCustomerName());
        assertEquals(new BigDecimal("1577.00"), result.getBillAmount());
        assertEquals("BILL-2026-9088", result.getBillNumber());
        assertEquals("2026-10-25", result.getDueDate());
        assertNotNull(result.getFetchRequestId());
    }

    @Test
    @DisplayName("Electricity bill fetch handles BFR004 (Payment received / no bill due) as verified zero-due state")
    void testElectricityFetchNoBillDueBFR004() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BillAvenueDtos.BillFetchResponse fetchResponse = new BillAvenueDtos.BillFetchResponse();
        fetchResponse.setResponseCode("001");
        fetchResponse.setFetchRequestId("REQ-FETCH-BFR004-123");
        fetchResponse.setBillAmountPaise(0L);
        fetchResponse.setCustomerName("RABINDRA PRASAD YADAV");
        fetchResponse.setErrorInfo(java.util.List.of(
                new BillAvenueDtos.ErrorInfo("BFR004", "Payment received for the billing period - no bill due")
        ));

        when(billAvenueClient.fetchBill(any(), any(), any(), any())).thenReturn(fetchResponse);

        BbpsDtos.ElectricityFetchRequest request = new BbpsDtos.ElectricityFetchRequest();
        request.setBillerId("NBPDCL000BHI01");
        request.setCustomerMobile("8004480444");
        request.setCustomerParams(java.util.Map.of("CA Number", "12720113063"));

        BbpsDtos.BillFetchResult result = bbpsService.fetchElectricityBill(userId, request, "127.0.0.1");

        assertNotNull(result);
        assertTrue(result.isSuccess(), "Result should be marked successful when no bill is due");
        assertTrue(result.isNoBillDue(), "noBillDue should be true");
        assertEquals("12720113063", result.getConsumerNumber());
        assertEquals("RABINDRA PRASAD YADAV", result.getCustomerName(), "Must return real electricity connection holder name, not the retailer's name");
        assertEquals(BigDecimal.ZERO, result.getBillAmount());
        assertEquals("Payment received for the billing period - no bill due", result.getMessage());
        assertNull(result.getErrorCode());
    }

    @Test
    @DisplayName("Electricity bill payment succeeds with fetchRequestId binding")
    void testElectricityPaySuccess() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        BillAvenueDtos.BillPayResponse payResp = new BillAvenueDtos.BillPayResponse();
        payResp.setResponseCode("000");
        payResp.setResponseReason("Successful");
        payResp.setTxnRefId("CC015267CBAA49221245");
        payResp.setApprovalRefNumber("AB123456");

        org.mockito.ArgumentCaptor<BillAvenueDtos.BillPayXmlRequest> captor =
                org.mockito.ArgumentCaptor.forClass(BillAvenueDtos.BillPayXmlRequest.class);
        when(billAvenueClient.payBillXml(captor.capture())).thenReturn(payResp);

        BbpsDtos.ElectricityPayRequest payRequest = new BbpsDtos.ElectricityPayRequest();
        payRequest.setBillerId("MSED00000MAH01");
        payRequest.setCustomerMobile("9892506507");
        payRequest.setAmount(new BigDecimal("1577.00"));
        payRequest.setFetchRequestId("REQ-FETCH-998877");
        payRequest.setIdempotencyKey("ELEC-IDEM-001");
        payRequest.setCustomerName("Ramesh Agrawal");
        payRequest.setBillNumber("BILL-2026-9088");
        payRequest.setDueDate("2026-10-25");
        payRequest.setCustomerParams(java.util.Map.of(
                "Consumer Number", "053000020111",
                "Billing Unit (BU)", "4102"
        ));

        BbpsDtos.ElectricityPayResponse response = bbpsService.payElectricityBill(userId, payRequest, "192.168.1.100");

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("CC015267CBAA49221245", response.getProviderTxnId());
        assertEquals("AB123456", response.getApprovalRefNo());
        assertEquals("053000020111", response.getConsumerNumber());
        assertEquals("Ramesh Agrawal", response.getCustomerName());

        // Verify request payload sent to BillAvenue
        BillAvenueDtos.BillPayXmlRequest captured = captor.getValue();
        assertEquals("MSED00000MAH01", captured.getBillerId());
        assertEquals(157700L, captured.getAmountPaise());
        assertEquals("REQ-FETCH-998877", captured.getFetchRequestId(), "Must bind same requestId from bill fetch as required by doc");
        assertEquals("Cash", captured.getPaymentMode());
    }

    @Test
    @DisplayName("Electricity payment confirmed failure marks transaction FAILED")
    void testElectricityPayFailureMarksFailed() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        BillAvenueDtos.BillPayResponse failResp = new BillAvenueDtos.BillPayResponse();
        failResp.setResponseCode("001");
        failResp.setResponseReason("Failure");
        BillAvenueDtos.ErrorInfo err = new BillAvenueDtos.ErrorInfo();
        err.setErrorCode("E049");
        err.setErrorMessage("Biller system unavailable");
        failResp.setErrorInfo(List.of(err));

        when(billAvenueClient.payBillXml(any())).thenReturn(failResp);

        BbpsDtos.ElectricityPayRequest payRequest = new BbpsDtos.ElectricityPayRequest();
        payRequest.setBillerId("MSED00000MAH01");
        payRequest.setCustomerMobile("9892506507");
        payRequest.setAmount(new BigDecimal("1577.00"));
        payRequest.setIdempotencyKey("ELEC-FAIL-001");
        payRequest.setCustomerParams(java.util.Map.of("Consumer Number", "053000020111", "Billing Unit (BU)", "4102"));

        BbpsDtos.ElectricityPayResponse response = bbpsService.payElectricityBill(userId, payRequest, "127.0.0.1");

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("FAILED", response.getStatus());
        assertTrue(response.getMessage().contains("Biller system unavailable"));
    }

    @Test
    @DisplayName("Electricity payment timeout keeps transaction PENDING")
    void testElectricityPayTimeoutKeepsPending() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        when(billAvenueClient.payBillXml(any())).thenThrow(new BillAvenueTimeoutException("Read timed out", new RuntimeException()));

        BbpsDtos.ElectricityPayRequest payRequest = new BbpsDtos.ElectricityPayRequest();
        payRequest.setBillerId("MSED00000MAH01");
        payRequest.setCustomerMobile("9892506507");
        payRequest.setAmount(new BigDecimal("1577.00"));
        payRequest.setIdempotencyKey("ELEC-TIMEOUT-001");
        payRequest.setCustomerParams(java.util.Map.of("Consumer Number", "053000020111", "Billing Unit (BU)", "4102"));

        BbpsDtos.ElectricityPayResponse response = bbpsService.payElectricityBill(userId, payRequest, "127.0.0.1");

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("PENDING", response.getStatus());
    }

    @Test
    @DisplayName("Loan lenders catalogue is accessible and filters by search")
    void testLoanBillerList() {
        List<BbpsDtos.LoanBillerInfo> allBillers = bbpsService.getLoanBillers(null);
        assertNotNull(allBillers);
        assertTrue(allBillers.size() >= 30, "Should have 30+ lenders/NBFCs configured");

        List<BbpsDtos.LoanBillerInfo> bajajBillers = bbpsService.getLoanBillers("Bajaj");
        assertNotNull(bajajBillers);
        assertFalse(bajajBillers.isEmpty());
        assertTrue(bajajBillers.stream().anyMatch(b -> b.getBillerId().equals("BFL000000NAT01")));

        List<BbpsDtos.LoanBillerInfo> muthoot = bbpsService.getLoanBillers("Muthoot");
        assertNotNull(muthoot);
        assertFalse(muthoot.isEmpty());
        assertTrue(muthoot.stream().anyMatch(b -> b.getBillerId().equals("MUTH00000NATX8")));

        // Search for DMI Finance
        List<BbpsDtos.LoanBillerInfo> dmi = bbpsService.getLoanBillers("DMI");
        assertNotNull(dmi);
        assertFalse(dmi.isEmpty(), "DMI Finance must be found");
        assertTrue(dmi.stream().anyMatch(b -> b.getBillerId().equals("DMIF00000NATMN")));

        // Search for Annapurna Finance Private Limited-MFI exactly as typed by user
        List<BbpsDtos.LoanBillerInfo> annapurnaExact = bbpsService.getLoanBillers("Annapurna Finance Private Limited-MFI");
        assertNotNull(annapurnaExact);
        assertFalse(annapurnaExact.isEmpty(), "Annapurna Finance Private Limited-MFI must be found");
        assertTrue(annapurnaExact.stream().anyMatch(b -> b.getBillerId().equals("ANNA00000NATUO")));

        // Search by partial text
        List<BbpsDtos.LoanBillerInfo> annapurnaPartial = bbpsService.getLoanBillers("Annapurna");
        assertNotNull(annapurnaPartial);
        assertFalse(annapurnaPartial.isEmpty());
        assertTrue(annapurnaPartial.stream().anyMatch(b -> b.getBillerId().equals("ANNA00000NATUO")));
    }

    @Test
    @DisplayName("Fetch loan bill succeeds and extracts bill amount, loan account, and borrower name")
    void testLoanFetchBillSuccess() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BillAvenueDtos.BillFetchResponse fetchResponse = new BillAvenueDtos.BillFetchResponse();
        fetchResponse.setResponseCode("000");
        fetchResponse.setFetchRequestId("REQ-LOAN-FETCH-1122");
        fetchResponse.setBillAmountPaise(450000L); // ₹4,500.00
        fetchResponse.setCustomerName("Sunil Sharma");
        fetchResponse.setBillNumber("EMI-OCT-2026");
        fetchResponse.setBillDate("2026-10-05");
        fetchResponse.setDueDate("2026-10-25");
        fetchResponse.setBillPeriod("Monthly EMI");

        when(billAvenueClient.fetchBill(any(), any(), any(), any())).thenReturn(fetchResponse);

        BbpsDtos.LoanFetchRequest request = new BbpsDtos.LoanFetchRequest();
        request.setBillerId("BFL000000NAT01");
        request.setCustomerMobile("9892506507");
        request.setCustomerParams(java.util.Map.of("Loan Account Number", "LAN9988776655"));

        BbpsDtos.BillFetchResult result = bbpsService.fetchLoanBill(userId, request, "127.0.0.1");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertFalse(result.isNoBillDue());
        assertEquals("BFL000000NAT01", result.getBillerId());
        assertEquals("Bajaj Finance Limited", result.getBillerName());
        assertEquals(new BigDecimal("4500.00"), result.getBillAmount());
        assertEquals("Sunil Sharma", result.getCustomerName());
        assertEquals("LAN9988776655", result.getConsumerNumber());
        assertEquals("REQ-LOAN-FETCH-1122", result.getFetchRequestId());
    }

    @Test
    @DisplayName("Loan repayment payment succeeds with fetchRequestId binding")
    void testLoanPaySuccess() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(invocation -> {
            Txn t = invocation.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(invocation -> {
            BbpsTransaction b = invocation.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            if (b.getCreatedAt() == null) b.setCreatedAt(java.time.Instant.now());
            return b;
        });

        BillAvenueDtos.BillPayResponse payResponse = new BillAvenueDtos.BillPayResponse();
        payResponse.setResponseCode("000");
        payResponse.setResponseReason("Successful");
        payResponse.setTxnRefId("BA-LOAN-REF-100200");
        payResponse.setApprovalRefNumber("APR-LN-999");

        when(billAvenueClient.payBillXml(any())).thenReturn(payResponse);

        BbpsDtos.LoanPayRequest payRequest = new BbpsDtos.LoanPayRequest();
        payRequest.setBillerId("BFL000000NAT01");
        payRequest.setCustomerMobile("9892506507");
        payRequest.setAmount(new BigDecimal("4500.00"));
        payRequest.setFetchRequestId("REQ-LOAN-FETCH-1122");
        payRequest.setIdempotencyKey("LOAN-IDEMP-001");
        payRequest.setCustomerParams(java.util.Map.of("Loan Account Number", "LAN9988776655"));
        payRequest.setCustomerName("Sunil Sharma");
        payRequest.setBillNumber("EMI-OCT-2026");
        payRequest.setDueDate("2026-10-25");

        BbpsDtos.LoanPayResponse response = bbpsService.payLoan(userId, payRequest, "192.168.1.100");

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("BA-LOAN-REF-100200", response.getProviderTxnId());
        assertEquals("APR-LN-999", response.getApprovalRefNo());
        assertEquals(new BigDecimal("4500.00"), response.getAmount());
        assertEquals("LAN9988776655", response.getLoanAccountNumber());

        // Verify XML payment request bound the fetchRequestId
        verify(billAvenueClient, times(1)).payBillXml(argThat(req ->
                "REQ-LOAN-FETCH-1122".equals(req.getFetchRequestId()) &&
                "BFL000000NAT01".equals(req.getBillerId()) &&
                req.getAmountPaise() == 450000L &&
                "Cash".equals(req.getPaymentMode())
        ));
    }

    @Test
    @DisplayName("Loan payment confirmed failure marks transaction FAILED")
    void testLoanPayFailureMarksFailed() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(invocation -> {
            Txn t = invocation.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(invocation -> {
            BbpsTransaction b = invocation.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            if (b.getCreatedAt() == null) b.setCreatedAt(java.time.Instant.now());
            return b;
        });

        BillAvenueDtos.BillPayResponse failResp = new BillAvenueDtos.BillPayResponse();
        failResp.setResponseCode("201");
        failResp.setResponseReason("FAILURE");
        failResp.setErrorMessage("Loan account closed or invalid");

        when(billAvenueClient.payBillXml(any())).thenReturn(failResp);

        BbpsDtos.LoanPayRequest payRequest = new BbpsDtos.LoanPayRequest();
        payRequest.setBillerId("BAJA00000NAT01");
        payRequest.setCustomerMobile("9892506507");
        payRequest.setAmount(new BigDecimal("2000.00"));
        payRequest.setIdempotencyKey("LOAN-FAIL-001");
        payRequest.setCustomerParams(java.util.Map.of("Loan Account Number", "LAN9988776655"));

        BbpsDtos.LoanPayResponse response = bbpsService.payLoan(userId, payRequest, "127.0.0.1");

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("FAILED", response.getStatus());
    }

    @Test
    @DisplayName("Annapurna Finance BFR008 (Unable to get bill details) is recognized as noBillDue with active session")
    void testAnnapurnaFinanceBFR008NoBillDue() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BillAvenueDtos.BillFetchResponse bfr008Resp = new BillAvenueDtos.BillFetchResponse();
        bfr008Resp.setResponseCode("001");
        bfr008Resp.setFetchRequestId("REQ-ANNA-25735642");
        bfr008Resp.setErrorInfo(List.of(new BillAvenueDtos.ErrorInfo("BFR008", "Unable to get bill details from Biller")));

        when(billAvenueClient.fetchBill(eq("ANNA00000NATUO"), any(), any(), any())).thenReturn(bfr008Resp);

        BbpsDtos.LoanFetchRequest request = new BbpsDtos.LoanFetchRequest();
        request.setBillerId("ANNA00000NATUO");
        request.setCustomerMobile("9892506507");
        request.setCustomerParams(java.util.Map.of("Loan Account Number", "25735642"));

        BbpsDtos.BillFetchResult result = bbpsService.fetchLoanBill(userId, request, "127.0.0.1");

        assertNotNull(result);
        assertTrue(result.isSuccess(), "BFR008 must be treated as successful account fetch with no bill due");
        assertTrue(result.isNoBillDue(), "noBillDue must be true for BFR008");
        assertEquals("ANNA00000NATUO", result.getBillerId());
        assertEquals("25735642", result.getConsumerNumber());
        assertEquals(BigDecimal.ZERO, result.getBillAmount());
        assertEquals("REQ-ANNA-25735642", result.getFetchRequestId());
    }

    @Test
    @DisplayName("DMI Finance automatically adapts Loan Account Number to Loan ID to satisfy BBPS schema")
    void testDmiFinanceParameterAdaptation() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BillAvenueDtos.BillFetchResponse dmiSuccess = new BillAvenueDtos.BillFetchResponse();
        dmiSuccess.setResponseCode("000");
        dmiSuccess.setFetchRequestId("REQ-DMI-57662896");
        dmiSuccess.setBillAmountPaise(325000L); // ₹3,250.00
        dmiSuccess.setCustomerName("DMI Borrower");

        when(billAvenueClient.fetchBill(eq("DMIF00000NATMN"), any(), any(), any())).thenReturn(dmiSuccess);

        BbpsDtos.LoanFetchRequest request = new BbpsDtos.LoanFetchRequest();
        request.setBillerId("DMIF00000NATMN");
        request.setCustomerMobile("9892506507");
        // User entered "Loan Account Number", which should be mapped to "Loan ID"
        request.setCustomerParams(java.util.Map.of("Loan Account Number", "DMI0057662896"));

        BbpsDtos.BillFetchResult result = bbpsService.fetchLoanBill(userId, request, "127.0.0.1");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("DMIF00000NATMN", result.getBillerId());
        assertEquals("DMI0057662896", result.getConsumerNumber());
        assertEquals(new BigDecimal("3250.00"), result.getBillAmount());

        // Verify that billAvenueClient received "Loan ID" parameter name, not raw "Loan Account Number"
        verify(billAvenueClient).fetchBill(
                eq("DMIF00000NATMN"),
                argThat(inputs -> inputs.stream().anyMatch(i -> "Loan ID".equals(i.getParamName()) && "DMI0057662896".equals(i.getParamValue()))),
                eq("9892506507"),
                any()
        );
    }

    @Test
    @DisplayName("Credit card fetch adapts 16-digit card number and mobile to Last 4 Digits of Credit Card and Registered Mobile No")
    void testCreditCardBillFetchParameterAdaptation() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BillAvenueDtos.BillFetchResponse axisSuccess = new BillAvenueDtos.BillFetchResponse();
        axisSuccess.setResponseCode("000");
        axisSuccess.setFetchRequestId("REQ-AXIS-998877");
        axisSuccess.setBillAmountPaise(1577000L); // ₹15,770.00
        axisSuccess.setCustomerName("Srinivas");
        axisSuccess.setDueDate("2026-11-15");
        axisSuccess.setBillNumber("BILL-AXIS-01");

        when(billAvenueClient.fetchBill(eq("AXIS00000NATKF"), any(), any(), any(), eq("MOB"), any())).thenReturn(axisSuccess);

        BbpsDtos.CreditCardFetchRequest request = new BbpsDtos.CreditCardFetchRequest();
        request.setBillerId("AXIS00000NATKF");
        request.setCustomerMobile("7292987918");
        // User/client supplied "Credit Card Number" and "Mobile Number"
        request.setCustomerParams(java.util.Map.of(
                "Credit Card Number", "6529570000390998",
                "Mobile Number", "7292987918"
        ));

        BbpsDtos.BillFetchResult result = bbpsService.fetchCreditCardBill(userId, request, "127.0.0.1");

        assertNotNull(result);
        assertTrue(result.isSuccess(), "Credit card bill fetch should succeed");
        assertEquals("AXIS00000NATKF", result.getBillerId());
        assertEquals("•••• 0998", result.getConsumerNumber());
        assertEquals(new BigDecimal("15770.00"), result.getBillAmount());
        assertEquals("Srinivas", result.getCustomerName());

        // Verify that BillAvenue received the exact official BBPS parameters:
        // "Last 4 Digits of Credit Card" with value "0998"
        // "Registered Mobile No" with value "7292987918"
        verify(billAvenueClient).fetchBill(
                eq("AXIS00000NATKF"),
                argThat(inputs -> inputs.stream().anyMatch(i -> "Last 4 Digits of Credit Card".equals(i.getParamName()) && "0998".equals(i.getParamValue()))
                        && inputs.stream().anyMatch(i -> "Registered Mobile No".equals(i.getParamName()) && "7292987918".equals(i.getParamValue()))),
                eq("7292987918"),
                any(),
                eq("MOB"),
                any()
        );
    }

    @Test
    @DisplayName("Credit card payment dispatches official Last 4 Digits of Credit Card and Registered Mobile No")
    void testCreditCardPaymentParameterMapping() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(invocation -> {
            Txn t = invocation.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(invocation -> {
            BbpsTransaction b = invocation.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            if (b.getCreatedAt() == null) b.setCreatedAt(java.time.Instant.now());
            return b;
        });

        BillAvenueDtos.BillPayResponse payResp = new BillAvenueDtos.BillPayResponse();
        payResp.setResponseCode("000");
        payResp.setResponseReason("Successful");
        payResp.setTxnRefId("CC015062BAAE00071903");
        payResp.setApprovalRefNumber("AB123456");

        when(billAvenueClient.payBillXml(any())).thenReturn(payResp);

        BbpsDtos.CreditCardPayRequest payRequest = new BbpsDtos.CreditCardPayRequest();
        payRequest.setBillerId("AXIS00000NATKF");
        payRequest.setCustomerMobile("7292987918");
        payRequest.setAmount(new BigDecimal("1500.00"));
        payRequest.setIdempotencyKey("CC-PAY-TEST-001");
        payRequest.setFetchRequestId("REQ-AXIS-998877");
        payRequest.setCustomerParams(java.util.Map.of(
                "Credit Card Number", "6529570000390998",
                "Mobile Number", "7292987918"
        ));

        BbpsDtos.CreditCardPayResponse response = bbpsService.payCreditCardBill(userId, payRequest, "127.0.0.1");

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("0998", response.getCardLastFour());

        // Verify that billAvenueClient payBillXml received "Last 4 Digits of Credit Card" = 0998
        verify(billAvenueClient).payBillXml(
                argThat(req -> req.getInputParams().stream().anyMatch(i -> "Last 4 Digits of Credit Card".equals(i.getParamName()) && "0998".equals(i.getParamValue()))
                        && req.getInputParams().stream().anyMatch(i -> "Registered Mobile No".equals(i.getParamName()) && "7292987918".equals(i.getParamValue())))
        );
    }

    // ==========================================
    // FASTAG BILL PAYMENT UNIT TESTS
    // ==========================================

    @Test
    @DisplayName("FASTag billers catalogue returns verified issuing banks and supports search filtering")
    void testFastagBillersCatalogueAndSearch() {
        List<BbpsDtos.FastagBillerInfo> allBillers = bbpsService.getFastagBillers(null);
        assertNotNull(allBillers);
        assertTrue(allBillers.size() >= 30, "Expected at least 30 verified FASTag billers");

        // Verify ICICI FASTag exists
        Optional<BbpsDtos.FastagBillerInfo> icici = allBillers.stream()
                .filter(b -> "TOLL00000NAT72".equals(b.getBillerId()))
                .findFirst();
        assertTrue(icici.isPresent());
        assertEquals("ICICI Bank FASTag", icici.get().getBillerName());
        assertEquals("FASTag", icici.get().getCategory());
        assertNotNull(icici.get().getBillerFetchRequirement());

        // Test search filter for "State Bank" or "SBI"
        List<BbpsDtos.FastagBillerInfo> sbiResults = bbpsService.getFastagBillers("State Bank");
        assertFalse(sbiResults.isEmpty());
        assertTrue(sbiResults.stream().anyMatch(b -> b.getBillerId().equals("SBIB00000NAT25")));

        // Test case-insensitive search
        List<BbpsDtos.FastagBillerInfo> paytmResults = bbpsService.getFastagBillers("airtel");
        assertFalse(paytmResults.isEmpty());
    }

    @Test
    @DisplayName("Successful FASTag Bill Fetch with VRN and mobile number")
    void testFetchFastagBillSuccess() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BillAvenueDtos.BillFetchResponse mockFetch = BillAvenueDtos.BillFetchResponse.builder()
                .responseCode("000")
                .responseReason("Successful")
                .fetchRequestId("FETCH-FT-991188")
                .billerId("TOLL00000NAT72")
                .customerName("Amit Sharma")
                .billAmountPaise(50000L) // ₹500.00
                .billNumber("FT-INV-5001")
                .billDate("04-11-2026")
                .dueDate("15-11-2026")
                .additionalInfo(List.of(new BillAvenueDtos.InfoItem("Tag Status", "Active")))
                .build();

        when(billAvenueClient.fetchBill(eq("TOLL00000NAT72"), any(), eq("9876543210"), any(), eq("AGT"), any()))
                .thenReturn(mockFetch);

        BbpsDtos.FastagFetchRequest fetchReq = new BbpsDtos.FastagFetchRequest();
        fetchReq.setBillerId("TOLL00000NAT72");
        fetchReq.setCustomerMobile("9876543210");
        fetchReq.setCustomerParams(java.util.Map.of("Vehicle Registration Number", "MH12AB1234"));

        BbpsDtos.BillFetchResult result = bbpsService.fetchFastagBill(userId, fetchReq, "127.0.0.1");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("FETCH-FT-991188", result.getFetchRequestId());
        assertEquals("MH12AB1234", result.getConsumerNumber());
        assertEquals("Amit Sharma", result.getCustomerName());
        assertEquals(new BigDecimal("500.00"), result.getBillAmount());
        assertEquals("TOLL00000NAT72", result.getBillerId());
    }

    @Test
    @DisplayName("FASTag Bill Fetch with zero dues allows flexible adhoc recharge")
    void testFetchFastagBillZeroDuesAdhocAllowed() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BillAvenueDtos.BillFetchResponse mockFetch = BillAvenueDtos.BillFetchResponse.builder()
                .responseCode("000")
                .responseReason("Successful")
                .fetchRequestId("FETCH-FT-ZERO-01")
                .billerId("TOLL00000NAT72")
                .customerName("Pooja Verma")
                .billAmountPaise(0L) // ₹0.00
                .build();

        when(billAvenueClient.fetchBill(eq("TOLL00000NAT72"), any(), eq("9876543210"), any(), eq("AGT"), any()))
                .thenReturn(mockFetch);

        BbpsDtos.FastagFetchRequest fetchReq = new BbpsDtos.FastagFetchRequest();
        fetchReq.setBillerId("TOLL00000NAT72");
        fetchReq.setCustomerMobile("9876543210");
        fetchReq.setCustomerParams(java.util.Map.of("Vehicle Registration Number", "DL01CA1234"));

        BbpsDtos.BillFetchResult result = bbpsService.fetchFastagBill(userId, fetchReq, "127.0.0.1");

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals(BigDecimal.ZERO, result.getBillAmount());
        assertEquals("DL01CA1234", result.getConsumerNumber());
    }

    @Test
    @DisplayName("Successful FASTag Bill Payment")
    void testPayFastagBillSuccess() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            if (b.getCreatedAt() == null) b.setCreatedAt(Instant.now());
            return b;
        });

        BillAvenueDtos.BillPayResponse payResp = new BillAvenueDtos.BillPayResponse();
        payResp.setResponseCode("000");
        payResp.setResponseReason("Successful");
        payResp.setTxnRefId("FT015062BAAE00071903");
        payResp.setApprovalRefNumber("FT-APPR-998877");

        when(billAvenueClient.payBillXml(any())).thenReturn(payResp);

        BbpsDtos.FastagPayRequest payReq = new BbpsDtos.FastagPayRequest();
        payReq.setBillerId("TOLL00000NAT72");
        payReq.setVehicleNumber("MH12AB1234");
        payReq.setCustomerMobile("9876543210");
        payReq.setAmount(new BigDecimal("500.00"));
        payReq.setIdempotencyKey("FT-IDEM-001");
        payReq.setFetchRequestId("FETCH-FT-991188");
        payReq.setCustomerParams(java.util.Map.of("Vehicle Registration Number", "MH12AB1234"));

        BbpsDtos.FastagPayResponse response = bbpsService.payFastagBill(userId, payReq, "127.0.0.1");

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("MH12AB1234", response.getVehicleNumber());
        assertEquals("FT015062BAAE00071903", response.getProviderTxnId());
        assertEquals("FT-APPR-998877", response.getApprovalRefNo());
    }

    @Test
    @DisplayName("FASTag Bill Payment failure marks transaction FAILED")
    void testPayFastagBillProviderFailureMarksFailed() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            if (b.getCreatedAt() == null) b.setCreatedAt(Instant.now());
            return b;
        });

        BillAvenueDtos.BillPayResponse failResp = new BillAvenueDtos.BillPayResponse();
        failResp.setResponseCode("BPR001");
        failResp.setResponseReason("NPCI Tag Central Switch Unavailable");

        when(billAvenueClient.payBillXml(any())).thenReturn(failResp);

        BbpsDtos.FastagPayRequest payReq = new BbpsDtos.FastagPayRequest();
        payReq.setBillerId("TOLL00000NAT72");
        payReq.setVehicleNumber("MH12AB1234");
        payReq.setCustomerMobile("9876543210");
        payReq.setCustomerParams(java.util.Map.of("Vehicle Registration Number", "MH12AB1234"));
        payReq.setAmount(new BigDecimal("500.00"));
        payReq.setIdempotencyKey("FT-IDEM-FAIL-01");

        BbpsDtos.FastagPayResponse response = bbpsService.payFastagBill(userId, payReq, "127.0.0.1");

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("FAILED", response.getStatus());
    }

    @Test
    @DisplayName("FASTag Bill Payment timeout keeps transaction PENDING")
    void testPayFastagBillTimeoutKeepsPending() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            if (t.getId() == null) t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            if (b.getCreatedAt() == null) b.setCreatedAt(Instant.now());
            return b;
        });

        when(billAvenueClient.payBillXml(any())).thenThrow(new BillAvenueTimeoutException("Read timeout to BillAvenue gateway", null));

        BbpsDtos.FastagPayRequest payReq = new BbpsDtos.FastagPayRequest();
        payReq.setBillerId("TOLL00000NAT72");
        payReq.setVehicleNumber("MH12AB1234");
        payReq.setCustomerMobile("9876543210");
        payReq.setCustomerParams(java.util.Map.of("Vehicle Registration Number", "MH12AB1234"));
        payReq.setAmount(new BigDecimal("500.00"));
        payReq.setIdempotencyKey("FT-IDEM-TIMEOUT-01");

        BbpsDtos.FastagPayResponse response = bbpsService.payFastagBill(userId, payReq, "127.0.0.1");

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("PENDING", response.getStatus());
    }

    @Test
    @DisplayName("FASTag Bill Payment idempotency returns existing transaction without duplicate provider call")
    void testPayFastagBillIdempotency() {
        BbpsTransaction existing = new BbpsTransaction();
        existing.setId(UUID.randomUUID());
        existing.setMerchantRefNo("MER-FT-123456");
        existing.setProviderTxnId("FT015062BAAE00071903");
        existing.setApprovalRefNo("APPR-FT-99");
        existing.setStatus("SUCCESS");
        existing.setAmount(new BigDecimal("500.00"));
        existing.setConsumerNumber("MH12AB1234");
        existing.setVehicleNumber("MH12AB1234");
        existing.setBillerId("TOLL00000NAT72");
        existing.setBillerName("ICICI Bank FASTag");
        existing.setIdempotencyKey("FT-IDEM-DUPLICATE-01");

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey("FT-IDEM-DUPLICATE-01")).thenReturn(Optional.of(existing));

        BbpsDtos.FastagPayRequest payReq = new BbpsDtos.FastagPayRequest();
        payReq.setBillerId("TOLL00000NAT72");
        payReq.setVehicleNumber("MH12AB1234");
        payReq.setCustomerMobile("9876543210");
        payReq.setCustomerParams(java.util.Map.of("Vehicle Registration Number", "MH12AB1234"));
        payReq.setAmount(new BigDecimal("500.00"));
        payReq.setIdempotencyKey("FT-IDEM-DUPLICATE-01");

        BbpsDtos.FastagPayResponse response = bbpsService.payFastagBill(userId, payReq, "127.0.0.1");

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("FT015062BAAE00071903", response.getProviderTxnId());

        verify(billAvenueClient, never()).payBillXml(any());
    }

    // ==========================================
    // AGENT COLLECTION (CMS) TEST SUITE
    // ==========================================

    @Test
    @DisplayName("Agent Collection billers query returns the 4 official registered billers and filters by search")
    void testGetAgentCollectionBillers_SuccessAndSearch() {
        List<BbpsDtos.AgentCollectionBillerInfo> allBillers = bbpsService.getAgentCollectionBillers(null);
        assertNotNull(allBillers);
        assertEquals(4, allBillers.size(), "Expected exactly 4 official registered billers");

        List<BbpsDtos.AgentCollectionBillerInfo> bajaj = bbpsService.getAgentCollectionBillers("Bajaj");
        assertNotNull(bajaj);
        assertEquals(1, bajaj.size());
        assertEquals("BAJA00000NAT9L", bajaj.get(0).getBillerId());
        assertEquals("Bajaj Finance Limited Agent Collection", bajaj.get(0).getBillerName());

        List<BbpsDtos.AgentCollectionBillerInfo> dmi = bbpsService.getAgentCollectionBillers("DMI");
        assertNotNull(dmi);
        assertEquals(1, dmi.size());
        assertEquals("DMIH00020NATNH", dmi.get(0).getBillerId());

        List<BbpsDtos.AgentCollectionBillerInfo> hdb = bbpsService.getAgentCollectionBillers("HDB");
        assertNotNull(hdb);
        assertEquals(1, hdb.size());
        assertEquals("HDBF00019NATJC", hdb.get(0).getBillerId());

        List<BbpsDtos.AgentCollectionBillerInfo> hira = bbpsService.getAgentCollectionBillers("Hiranandani");
        assertNotNull(hira);
        assertEquals(1, hira.size());
        assertEquals("HIRA00027NAT83", hira.get(0).getBillerId());
    }

    @Test
    @DisplayName("Agent Collection bill fetch resolves required parameters and adhoc bill details")
    void testFetchAgentCollectionBill_Success() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BillAvenueDtos.BillFetchResponse mockFetchResp = BillAvenueDtos.BillFetchResponse.builder()
                .responseCode("000")
                .responseReason("Successful")
                .customerName("Prince Prince56")
                .billAmountPaise(0L)
                .fetchRequestId("REQ-AC-12345")
                .build();
        when(billAvenueClient.fetchBill(eq("BAJA00000NAT9L"), any(), eq("9876543210"), any(), any(), any()))
                .thenReturn(mockFetchResp);

        BbpsDtos.AgentCollectionFetchRequest fetchReq = new BbpsDtos.AgentCollectionFetchRequest();
        fetchReq.setBillerId("BAJA00000NAT9L");
        fetchReq.setCustomerMobile("9876543210");
        fetchReq.setCustomerParams(java.util.Map.of(
                "Agent ID", "SUPZL2002MFIALLALL",
                "Collection Reference Number", "REF-2026-99"
        ));

        BbpsDtos.BillFetchResult result = bbpsService.fetchAgentCollectionBill(userId, fetchReq, "127.0.0.1");
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("BAJA00000NAT9L", result.getBillerId());
        assertEquals("Prince Prince56", result.getCustomerName());
        assertTrue(result.getBillerName().contains("Bajaj Finance"));
    }

    @Test
    @DisplayName("Agent Collection bill fetch returns failure when provider rejects account (wrong biller or invalid ID)")
    void testFetchAgentCollectionBill_ProviderRejection() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());

        BillAvenueDtos.BillFetchResponse rejectionResp = BillAvenueDtos.BillFetchResponse.builder()
                .responseCode("001")
                .responseReason("Invalid customer account")
                .errorInfo(java.util.List.of(new BillAvenueDtos.ErrorInfo("BVR001", "No records found for Agent Code")))
                .build();
        when(billAvenueClient.fetchBill(eq("DMIH00020NATNH"), any(), any(), any(), any(), any()))
                .thenReturn(rejectionResp);

        BbpsDtos.AgentCollectionFetchRequest fetchReq = new BbpsDtos.AgentCollectionFetchRequest();
        fetchReq.setBillerId("DMIH00020NATNH");
        fetchReq.setCustomerMobile("9876543210");
        fetchReq.setCustomerParams(java.util.Map.of(
                "Agent Code", "INVALID-CODE-999"
        ));

        BbpsDtos.BillFetchResult result = bbpsService.fetchAgentCollectionBill(userId, fetchReq, "127.0.0.1");
        assertNotNull(result);
        assertFalse(result.isSuccess(), "Rejection should produce success=false");
        assertEquals("DMIH00020NATNH", result.getBillerId());
        assertTrue(result.getMessage().contains("No records found for Agent Code") || result.getMessage().contains("Unable to verify"));
    }

    @Test
    @DisplayName("Successful Agent Collection payment confirms with BillAvenue")
    void testPayAgentCollectionBill_Success() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        BillAvenueDtos.BillPayResponse payResp = new BillAvenueDtos.BillPayResponse();
        payResp.setResponseCode("000");
        payResp.setResponseReason("Successful");
        payResp.setTxnRefId("AC019999BAAE00011111");
        payResp.setApprovalRefNumber("AB778899");
        when(billAvenueClient.payBillXml(any())).thenReturn(payResp);

        BbpsDtos.AgentCollectionPayRequest payReq = new BbpsDtos.AgentCollectionPayRequest();
        payReq.setBillerId("BAJA00000NAT9L");
        payReq.setCustomerMobile("9876543210");
        payReq.setAgentCode("AG-776655");
        payReq.setCollectionRef("REF-2026-99");
        payReq.setCustomerName("Ramesh Kumar");
        payReq.setAmount(new BigDecimal("2500.00"));
        payReq.setIdempotencyKey("AC-IDEM-SUCCESS-01");
        payReq.setCustomerParams(java.util.Map.of("Agent ID", "AG-776655"));

        BbpsDtos.AgentCollectionPayResponse response = bbpsService.payAgentCollectionBill(userId, payReq, "127.0.0.1");

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("AC019999BAAE00011111", response.getProviderTxnId());
        assertEquals("AB778899", response.getApprovalRefNo());
        assertEquals("AG-776655", response.getAgentCode());
        assertEquals("REF-2026-99", response.getCollectionRef());
    }

    @Test
    @DisplayName("Agent Collection provider failure marks transaction FAILED")
    void testPayAgentCollectionBill_ProviderFailureMarksFailed() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        BillAvenueDtos.BillPayResponse failResp = new BillAvenueDtos.BillPayResponse();
        failResp.setResponseCode("BFR004");
        failResp.setResponseReason("Invalid Agent Code or Collection Reference");
        when(billAvenueClient.payBillXml(any())).thenReturn(failResp);

        BbpsDtos.AgentCollectionPayRequest payReq = new BbpsDtos.AgentCollectionPayRequest();
        payReq.setBillerId("BAJA00000NAT9L");
        payReq.setCustomerMobile("9876543210");
        payReq.setAgentCode("AG-INVALID");
        payReq.setAmount(new BigDecimal("2500.00"));
        payReq.setIdempotencyKey("AC-IDEM-FAIL-01");
        payReq.setCustomerParams(java.util.Map.of("Agent ID", "AG-INVALID"));

        BbpsDtos.AgentCollectionPayResponse response = bbpsService.payAgentCollectionBill(userId, payReq, "127.0.0.1");

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("FAILED", response.getStatus());
    }

    @Test
    @DisplayName("Agent Collection provider timeout leaves transaction PENDING")
    void testPayAgentCollectionBill_TimeoutLeavesPending() {
        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey(anyString())).thenReturn(Optional.empty());

        when(txnRepository.save(any(Txn.class))).thenAnswer(i -> {
            Txn t = i.getArgument(0);
            t.setId(UUID.randomUUID());
            return t;
        });

        when(bbpsTransactionRepository.save(any(BbpsTransaction.class))).thenAnswer(i -> {
            BbpsTransaction b = i.getArgument(0);
            if (b.getId() == null) b.setId(UUID.randomUUID());
            return b;
        });

        when(billAvenueClient.payBillXml(any())).thenThrow(new BillAvenueTimeoutException("Read timeout to BillAvenue gateway", null));

        BbpsDtos.AgentCollectionPayRequest payReq = new BbpsDtos.AgentCollectionPayRequest();
        payReq.setBillerId("BAJA00000NAT9L");
        payReq.setCustomerMobile("9876543210");
        payReq.setAgentCode("AG-776655");
        payReq.setAmount(new BigDecimal("2500.00"));
        payReq.setIdempotencyKey("AC-IDEM-TIMEOUT-01");
        payReq.setCustomerParams(java.util.Map.of("Agent ID", "AG-776655"));

        BbpsDtos.AgentCollectionPayResponse response = bbpsService.payAgentCollectionBill(userId, payReq, "127.0.0.1");

        assertNotNull(response);
        assertFalse(response.isSuccess());
        assertEquals("PENDING", response.getStatus());
    }

    @Test
    @DisplayName("Agent Collection idempotency returns existing transaction without duplicate provider call")
    void testPayAgentCollectionBill_Idempotency() {
        BbpsTransaction existing = new BbpsTransaction();
        existing.setId(UUID.randomUUID());
        existing.setMerchantRefNo("MER-AC-123456");
        existing.setProviderTxnId("AC019999BAAE00011111");
        existing.setApprovalRefNo("APPR-AC-99");
        existing.setStatus("SUCCESS");
        existing.setAmount(new BigDecimal("2500.00"));
        existing.setConsumerNumber("AG-776655");
        existing.setAgentCode("AG-776655");
        existing.setCollectionRef("REF-2026-99");
        existing.setAgentName("Ramesh Kumar");
        existing.setBillerId("BAJA00000NAT9L");
        existing.setBillerName("Bajaj Finance Limited Agent Collection");
        existing.setIdempotencyKey("AC-IDEM-DUPLICATE-01");

        when(userRepository.findById(userId)).thenReturn(Optional.of(testUser));
        when(userServiceRepository.findByUserIdAndServiceType(userId, ServiceType.BBPS)).thenReturn(Optional.empty());
        when(bbpsTransactionRepository.findByIdempotencyKey("AC-IDEM-DUPLICATE-01")).thenReturn(Optional.of(existing));

        BbpsDtos.AgentCollectionPayRequest payReq = new BbpsDtos.AgentCollectionPayRequest();
        payReq.setBillerId("BAJA00000NAT9L");
        payReq.setCustomerMobile("9876543210");
        payReq.setAgentCode("AG-776655");
        payReq.setAmount(new BigDecimal("2500.00"));
        payReq.setIdempotencyKey("AC-IDEM-DUPLICATE-01");
        payReq.setCustomerParams(java.util.Map.of("Agent ID", "AG-776655"));

        BbpsDtos.AgentCollectionPayResponse response = bbpsService.payAgentCollectionBill(userId, payReq, "127.0.0.1");

        assertNotNull(response);
        assertTrue(response.isSuccess());
        assertEquals("SUCCESS", response.getStatus());
        assertEquals("AC019999BAAE00011111", response.getProviderTxnId());

        verify(billAvenueClient, never()).payBillXml(any());
    }
}
