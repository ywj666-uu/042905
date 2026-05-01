package com.timebank.repository;

import com.timebank.entity.SimulatedBlock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SimulatedBlockRepository extends JpaRepository<SimulatedBlock, Long> {
    
    Optional<SimulatedBlock> findByBlockHash(String blockHash);
    
    Optional<SimulatedBlock> findByBlockNumber(Long blockNumber);
    
    List<SimulatedBlock> findByChainIdOrderByBlockNumberDesc(String chainId);
    
    List<SimulatedBlock> findByChainIdAndStatusOrderByBlockNumberDesc(String chainId, String status);
    
    List<SimulatedBlock> findByFromCityOrToCityOrderByBlockNumberDesc(String fromCity, String toCity);
    
    @Query("SELECT b FROM SimulatedBlock b WHERE b.chainId = :chainId ORDER BY b.blockNumber DESC LIMIT 1")
    Optional<SimulatedBlock> findLatestBlock(@Param("chainId") String chainId);
    
    @Query("SELECT MAX(b.blockNumber) FROM SimulatedBlock b WHERE b.chainId = :chainId")
    Long findMaxBlockNumber(@Param("chainId") String chainId);
    
    @Query("SELECT b FROM SimulatedBlock b WHERE b.chainId = :chainId AND b.blockNumber > :sinceBlock ORDER BY b.blockNumber ASC")
    List<SimulatedBlock> findBlocksSince(@Param("chainId") String chainId, @Param("sinceBlock") Long sinceBlock);
    
    @Query("SELECT b FROM SimulatedBlock b WHERE (b.fromCity = :city OR b.toCity = :city) AND b.status = 'CONFIRMED' ORDER BY b.blockNumber DESC")
    List<SimulatedBlock> findConfirmedBlocksByCity(@Param("city") String city);
    
    @Query("SELECT SUM(b.totalAmount) FROM SimulatedBlock b WHERE b.chainId = :chainId AND b.status = 'CONFIRMED'")
    Double sumTotalAmountByChainId(@Param("chainId") String chainId);
    
    @Query("SELECT COUNT(b) FROM SimulatedBlock b WHERE b.chainId = :chainId")
    long countBlocksByChainId(@Param("chainId") String chainId);
    
    boolean existsByBlockHash(String blockHash);
    
    boolean existsByBlockNumber(Long blockNumber);
}
