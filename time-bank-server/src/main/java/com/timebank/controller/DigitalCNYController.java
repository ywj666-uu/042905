package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.DigitalCNYTransaction;
import com.timebank.security.UserPrincipal;
import com.timebank.service.DigitalCNYService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/digital-cny")
@RequiredArgsConstructor
public class DigitalCNYController {
    
    private final DigitalCNYService digitalCNYService;
    
    @GetMapping("/public/status")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSystemStatus() {
        Map<String, Object> status = digitalCNYService.getSystemStatus();
        status.put("description", "数字人民币智能合约模拟服务");
        return ResponseEntity.ok(ApiResponse.success(status));
    }
    
    @GetMapping("/public/transaction/{transactionId}")
    public ResponseEntity<ApiResponse<DigitalCNYTransaction>> getTransactionByTransactionId(
            @PathVariable String transactionId) {
        return digitalCNYService.getTransactionByTransactionId(transactionId)
                .map(tx -> ResponseEntity.ok(ApiResponse.success(tx)))
                .orElse(ResponseEntity.ok(ApiResponse.error("交易不存在")));
    }
    
    @GetMapping("/public/transfer/{transferId}")
    public ResponseEntity<ApiResponse<DigitalCNYTransaction>> getTransactionByTransferId(
            @PathVariable String transferId) {
        return digitalCNYService.getTransactionByCrossCityTransferId(transferId)
                .map(tx -> ResponseEntity.ok(ApiResponse.success(tx)))
                .orElse(ResponseEntity.ok(ApiResponse.error("关联交易不存在")));
    }
    
    @GetMapping("/me/wallet")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getMyWallet(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        String walletAddress = digitalCNYService.getOrCreateWallet(userPrincipal.getId());
        Double balance = digitalCNYService.getWalletBalance(walletAddress);
        
        Map<String, Object> wallet = new HashMap<>();
        wallet.put("walletAddress", walletAddress);
        wallet.put("balance", balance);
        wallet.put("currency", "CNY");
        wallet.put("isSimulated", true);
        wallet.put("userId", userPrincipal.getId());
        
        return ResponseEntity.ok(ApiResponse.success(wallet));
    }
    
    @GetMapping("/me/transactions")
    public ResponseEntity<ApiResponse<List<DigitalCNYTransaction>>> getMyTransactions(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestParam(required = false) String status) {
        
        List<DigitalCNYTransaction> transactions = digitalCNYService.getTransactionsByUser(userPrincipal.getId());
        
        if (status != null && !status.isEmpty()) {
            transactions = transactions.stream()
                    .filter(tx -> status.equals(tx.getStatus()))
                    .toList();
        }
        
        return ResponseEntity.ok(ApiResponse.success(transactions));
    }
    
    @PostMapping("/me/wallet/create")
    public ResponseEntity<ApiResponse<Map<String, Object>>> createWallet(
            @AuthenticationPrincipal UserPrincipal userPrincipal) {
        
        String walletAddress = digitalCNYService.getOrCreateWallet(userPrincipal.getId());
        
        Map<String, Object> result = new HashMap<>();
        result.put("walletAddress", walletAddress);
        result.put("message", "钱包已创建（模拟）");
        result.put("isSimulated", true);
        
        return ResponseEntity.ok(ApiResponse.success("钱包创建成功", result));
    }
    
    @PostMapping("/simulate/transfer")
    public ResponseEntity<ApiResponse<Map<String, Object>>> simulateTransfer(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @RequestBody Map<String, Object> request) {
        
        String fromWallet = (String) request.get("fromWallet");
        String toWallet = (String) request.get("toWallet");
        Object amountObj = request.get("amount");
        
        if (fromWallet == null) {
            fromWallet = digitalCNYService.getOrCreateWallet(userPrincipal.getId());
        }
        
        if (toWallet == null) {
            return ResponseEntity.ok(ApiResponse.error("请提供接收钱包地址"));
        }
        
        if (!(amountObj instanceof Number)) {
            return ResponseEntity.ok(ApiResponse.error("请提供有效金额"));
        }
        
        double amount = ((Number) amountObj).doubleValue();
        
        Map<String, Object> result = digitalCNYService.simulateTransfer(fromWallet, toWallet, amount);
        
        if (Boolean.TRUE.equals(result.get("success"))) {
            return ResponseEntity.ok(ApiResponse.success("转账成功", result));
        } else {
            return ResponseEntity.ok(ApiResponse.error((String) result.get("error")));
        }
    }
    
    @GetMapping("/public/city/{city}/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCityStats(@PathVariable String city) {
        Map<String, Object> stats = digitalCNYService.getSettlementStats(city);
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/public/transaction-types")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getTransactionTypes() {
        List<Map<String, String>> types = List.of(
                createTypeMap("CROSS_CITY_TRANSFER", "跨城转账", "跨城市时间币转账结算"),
                createTypeMap("DONATION_SETTLEMENT", "捐赠结算", "捐赠款项结算"),
                createTypeMap("SERVICE_SETTLEMENT", "服务结算", "服务交易结算"),
                createTypeMap("TIME_COIN_EXCHANGE", "时间币兑换", "时间币与数字人民币兑换"),
                createTypeMap("WALLET_WITHDRAWAL", "钱包提现", "数字人民币提现"),
                createTypeMap("WALLET_DEPOSIT", "钱包充值", "数字人民币充值")
        );
        
        return ResponseEntity.ok(ApiResponse.success(types));
    }
    
    @GetMapping("/public/statuses")
    public ResponseEntity<ApiResponse<List<Map<String, String>>>> getStatuses() {
        List<Map<String, String>> statuses = List.of(
                createStatusMap("PENDING", "待处理", "交易已创建，等待处理"),
                createStatusMap("INITIATED", "已发起", "交易已发起"),
                createStatusMap("SIGNING", "签名中", "正在进行交易签名"),
                createStatusMap("SUBMITTED", "已提交", "交易已提交到区块链"),
                createStatusMap("CONFIRMING", "确认中", "正在等待区块确认"),
                createStatusMap("CONFIRMED", "已确认", "交易已被区块链确认"),
                createStatusMap("SETTLING", "结算中", "正在进行银行结算"),
                createStatusMap("SETTLED", "已结算", "银行结算完成"),
                createStatusMap("COMPLETED", "已完成", "交易全部完成"),
                createStatusMap("FAILED", "失败", "交易失败"),
                createStatusMap("REVERSED", "已撤销", "交易已被撤销/冲正")
        );
        
        return ResponseEntity.ok(ApiResponse.success(statuses));
    }
    
    @GetMapping("/public/smart-contract/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getSmartContractInfo() {
        Map<String, Object> info = new HashMap<>();
        
        info.put("isSimulated", true);
        info.put("description", "数字人民币智能合约模拟实现");
        
        info.put("features", List.of(
                "自动执行转账规则",
                "跨城汇率自动转换",
                "交易条件自动验证",
                "自动触发结算流程",
                "不可篡改的交易记录"
        ));
        
        info.put("smartContractMethods", List.of(
                "transfer(): 执行转账",
                "validateTransfer(): 验证转账条件",
                "applyExchangeRate(): 应用汇率转换",
                "calculateFee(): 计算手续费",
                "settlePayment(): 触发结算"
        ));
        
        info.put("settlementWorkflow", List.of(
                "1. 智能合约验证交易条件",
                "2. 应用跨城汇率转换",
                "3. 计算并扣除手续费",
                "4. 提交到区块链确认",
                "5. 触发银行结算接口",
                "6. 更新双方钱包余额",
                "7. 发送交易完成通知"
        ));
        
        return ResponseEntity.ok(ApiResponse.success(info));
    }
    
    private Map<String, String> createTypeMap(String value, String label, String description) {
        Map<String, String> map = new HashMap<>();
        map.put("value", value);
        map.put("label", label);
        map.put("description", description);
        return map;
    }
    
    private Map<String, String> createStatusMap(String value, String label, String description) {
        Map<String, String> map = new HashMap<>();
        map.put("value", value);
        map.put("label", label);
        map.put("description", description);
        return map;
    }
}
