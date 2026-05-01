package com.timebank.controller;

import com.timebank.common.ApiResponse;
import com.timebank.entity.SimulatedBlock;
import com.timebank.service.SimulatedBlockchainService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/blockchain")
@RequiredArgsConstructor
public class BlockchainController {
    
    private final SimulatedBlockchainService blockchainService;
    
    @GetMapping("/public/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBlockchainInfo() {
        Map<String, Object> info = blockchainService.getBlockchainStats();
        info.put("isSimulated", true);
        info.put("description", "这是一个模拟的区块链实现，用于演示跨城时间通兑协议");
        return ResponseEntity.ok(ApiResponse.success(info));
    }
    
    @GetMapping("/public/blocks/latest")
    public ResponseEntity<ApiResponse<SimulatedBlock>> getLatestBlock() {
        SimulatedBlock block = blockchainService.getLatestBlock();
        return ResponseEntity.ok(ApiResponse.success(block));
    }
    
    @GetMapping("/public/blocks/height")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getBlockHeight() {
        Map<String, Object> result = new HashMap<>();
        result.put("height", blockchainService.getBlockHeight());
        result.put("timestamp", System.currentTimeMillis());
        return ResponseEntity.ok(ApiResponse.success(result));
    }
    
    @GetMapping("/public/blocks/{blockNumber}")
    public ResponseEntity<ApiResponse<SimulatedBlock>> getBlockByNumber(@PathVariable Long blockNumber) {
        return blockchainService.getBlockByNumber(blockNumber)
                .map(block -> ResponseEntity.ok(ApiResponse.success(block)))
                .orElse(ResponseEntity.ok(ApiResponse.error("区块不存在")));
    }
    
    @GetMapping("/public/blocks/hash/{blockHash}")
    public ResponseEntity<ApiResponse<SimulatedBlock>> getBlockByHash(@PathVariable String blockHash) {
        return blockchainService.getBlockByHash(blockHash)
                .map(block -> ResponseEntity.ok(ApiResponse.success(block)))
                .orElse(ResponseEntity.ok(ApiResponse.error("区块不存在")));
    }
    
    @GetMapping("/public/blocks/city/{city}")
    public ResponseEntity<ApiResponse<List<SimulatedBlock>>> getBlocksByCity(@PathVariable String city) {
        List<SimulatedBlock> blocks = blockchainService.getBlocksByCity(city);
        return ResponseEntity.ok(ApiResponse.success(blocks));
    }
    
    @GetMapping("/public/blocks/recent/{count}")
    public ResponseEntity<ApiResponse<List<SimulatedBlock>>> getRecentBlocks(@PathVariable Integer count) {
        List<SimulatedBlock> blocks = blockchainService.getLatestBlocks(Math.min(count, 50));
        return ResponseEntity.ok(ApiResponse.success(blocks));
    }
    
    @PostMapping("/genesis")
    public ResponseEntity<ApiResponse<SimulatedBlock>> createGenesisBlock() {
        SimulatedBlock block = blockchainService.createGenesisBlock();
        if (block != null) {
            return ResponseEntity.ok(ApiResponse.success("创世区块已创建", block));
        } else {
            return ResponseEntity.ok(ApiResponse.error("创世区块已存在"));
        }
    }
    
    @PostMapping("/mine")
    public ResponseEntity<ApiResponse<Map<String, Object>>> manualMine() {
        blockchainService.mineBlock();
        
        Map<String, Object> result = new HashMap<>();
        result.put("message", "挖矿已触发");
        result.put("newHeight", blockchainService.getBlockHeight());
        result.put("latestBlock", blockchainService.getLatestBlock());
        
        return ResponseEntity.ok(ApiResponse.success("挖矿成功", result));
    }
    
    @PostMapping("/submit")
    public ResponseEntity<ApiResponse<SimulatedBlock>> submitManualBlock(
            @RequestBody Map<String, Object> data) {
        
        SimulatedBlock block = blockchainService.submitManualBlock(data);
        return ResponseEntity.ok(ApiResponse.success("区块已提交", block));
    }
    
    @GetMapping("/public/stats")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getDetailedStats() {
        Map<String, Object> stats = new HashMap<>();
        
        Map<String, Object> blockchainStats = blockchainService.getBlockchainStats();
        stats.putAll(blockchainStats);
        
        SimulatedBlock latest = blockchainService.getLatestBlock();
        if (latest != null) {
            stats.put("latestBlockNumber", latest.getBlockNumber());
            stats.put("latestBlockHash", latest.getBlockHash());
            stats.put("latestBlockTime", latest.getBlockTimestamp());
            stats.put("latestBlockTransactions", latest.getTransactionCount());
        }
        
        stats.put("consensusMechanisms", List.of(
                "PROOF_OF_STAKE (权益证明)",
                "PROOF_OF_PARTICIPATION (参与证明)",
                "PROOF_OF_AUTHORITY (权威证明)",
                "PRACTICAL_BFT (实用拜占庭容错)"
        ));
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }
    
    @GetMapping("/public/protocol/info")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getProtocolInfo() {
        Map<String, Object> info = new HashMap<>();
        
        info.put("protocolName", "跨城时间通兑协议 (Cross-City Time Exchange Protocol)");
        info.put("version", "1.0.0");
        info.put("chainId", "time-bank-chain");
        info.put("blockInterval", "5秒");
        info.put("consensus", "Proof of Participation (参与证明)");
        info.put("blockSize", "最大100笔交易/区块");
        
        info.put("features", List.of(
                "跨城市时间币转账",
                "自动汇率转换",
                "去中心化结算",
                "不可篡改的交易记录",
                "智能合约自动化执行"
        ));
        
        info.put("crossCityWorkflow", List.of(
                "1. 用户发起跨城转账请求",
                "2. 系统扣除发起城市时间币",
                "3. 交易提交到模拟区块链",
                "4. 区块挖矿确认",
                "5. 数字人民币智能合约模拟结算",
                "6. 目标城市时间币发放",
                "7. 交易完成通知"
        ));
        
        return ResponseEntity.ok(ApiResponse.success(info));
    }
}
