package com.timebank.common;

public final class BusinessConstants {
    
    private BusinessConstants() {
    }
    
    public static final class ServiceStatus {
        public static final String AVAILABLE = "available";
        public static final String UNAVAILABLE = "unavailable";
        public static final String PAUSED = "paused";
        public static final String COMPLETED = "completed";
        public static final String DELETED = "deleted";
        
        private ServiceStatus() {}
    }
    
    public static final class TaskStatus {
        public static final String OPEN = "open";
        public static final String RECRUITING = "recruiting";
        public static final String ACTIVE = "active";
        public static final String COMPLETED = "completed";
        public static final String CANCELLED = "cancelled";
        public static final String EXPIRED = "expired";
        
        private TaskStatus() {}
    }
    
    public static final class OrderStatus {
        public static final String PENDING = "pending";
        public static final String ACCEPTED = "accepted";
        public static final String IN_PROGRESS = "in_progress";
        public static final String COMPLETED = "completed";
        public static final String CANCELLED = "cancelled";
        public static final String RATED = "rated";
        
        private OrderStatus() {}
    }
    
    public static final class TransactionType {
        public static final String EARN = "EARN";
        public static final String SPEND = "SPEND";
        public static final String DONATION = "DONATION";
        public static final String CROSS_CITY_TRANSFER_OUT = "CROSS_CITY_TRANSFER_OUT";
        public static final String CROSS_CITY_TRANSFER_IN = "CROSS_CITY_TRANSFER_IN";
        public static final String AR_TREASURE_REWARD = "AR_TREASURE_REWARD";
        public static final String CROSS_CITY_REFUND = "CROSS_CITY_REFUND";
        
        private TransactionType() {}
    }
    
    public static final class RecommendationDefaults {
        public static final int DEFAULT_COUNT = 10;
        public static final double BASE_SCORE_THRESHOLD = 0.3;
        public static final double RANDOM_FACTOR_MIN = 0.5;
        public static final double RANDOM_FACTOR_MAX = 1.0;
        public static final double RANDOM_WEIGHT = 0.2;
        public static final int CACHE_DAYS = 7;
        
        private RecommendationDefaults() {}
    }
    
    public static final class BooleanDefaults {
        public static final boolean DEFAULT_TRUE = true;
        public static final boolean DEFAULT_FALSE = false;
        public static final int DEFAULT_INT_ZERO = 0;
        public static final double DEFAULT_DOUBLE_ZERO = 0.0;
        
        private BooleanDefaults() {}
    }
}
