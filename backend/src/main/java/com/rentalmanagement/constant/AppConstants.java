package com.rentalmanagement.constant;

public final class AppConstants {

    private AppConstants() {}

    public static final String API_BASE = "/api/v1";
    public static final String AUTH_API = API_BASE + "/auth";
    public static final String ADMIN_API = API_BASE + "/admin";
    public static final String PROVIDER_API = API_BASE + "/providers";
    public static final String CUSTOMER_API = API_BASE + "/customers";
    public static final String CATEGORY_API = API_BASE + "/categories";
    public static final String ASSET_API = API_BASE + "/assets";
    public static final String RENTAL_REQUEST_API = API_BASE + "/rental-requests";
    public static final String RENTAL_API = API_BASE + "/rentals";
    public static final String PAYMENT_API = API_BASE + "/payments";
    public static final String WISHLIST_API = API_BASE + "/wishlist";
    public static final String FEEDBACK_API = API_BASE + "/feedback";
    public static final String NOTIFICATION_API = API_BASE + "/notifications";
    public static final String REPORT_API = API_BASE + "/reports";

    public static final int DEFAULT_PAGE = 0;
    public static final int DEFAULT_PAGE_SIZE = 10;
    public static final String DEFAULT_SORT_BY = "createdAt";
    public static final String DEFAULT_SORT_DIR = "desc";

    public static final String ROLE_ADMIN = "ROLE_ADMIN";
    public static final String ROLE_PROVIDER = "ROLE_PROVIDER";
    public static final String ROLE_CUSTOMER = "ROLE_CUSTOMER";

    public static final double PLATFORM_FEE_PERCENTAGE = 10.0;
    public static final double MONTHLY_PLATFORM_FEE = 499.0;
}
