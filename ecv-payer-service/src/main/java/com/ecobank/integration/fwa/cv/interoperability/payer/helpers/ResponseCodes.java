package com.ecobank.integration.fwa.cv.interoperability.payer.helpers;

public class ResponseCodes {

    public static final String ACCOUNT_CLOSED = "E41";
    public static final String ACCOUNT_CREATION_FAILED = "E64";
    public static final String ACCOUNT_STATUS_INVALID = "E42";
    public static final String ACCOUNT_STATUS_NO_DEPOST = "E43";
    public static final String ACCOUNT_STATUS_UNAUTHORIZE_STATE = "E44";
    public static final String ACCOUNT_VALIDATION_FAIL = "E40";

    public static final String AMOUNT_HIGHER_THAN_MAXIMUM_LIMIT = "K06";
    public static final String AMOUNT_IS_TOO_LOW_FOR_TRANSACTION = "K03";
    public static final String AMOUNT_LOWER_THAN_MINIMUM_LIMIT = "K05";
    public static final String AMT_ENTERED_GREATER_THAN_MAX_AMOUNT = "G06";
    public static final String AMT_ENTERED_LESS_THAN_MINI_AMOUNT = "G05";

    public static final String BENEFICIARY_RECEIVE_CCY_NOT_ALLOWED = "E89";

    public static final String CUSTOMER_CREATION_FAILED = "E63";
    public static final String DAILY_FREQUENCY_EXCEEDED = "E82";
    public static final String DAILY_LIMIT_EXCEEDED = "E81";
    public static final String DELIVERY_METHOD_NOT_ALLOWED = "E79";
    public static final String DESTINATION_BANK_AND_SENDING_BANK_THE_SAME = "E56";
    public static final String DIIFERENT_ACCOUNT_CURRENCY_NOT_ALLOWED = "K02";
    public static final String DUPLICATE_REFERENCE_NO = "E15";
    public static final String DUPLICATE_REQUEST = "E05";
    public static final String DUPLICATE_TRANSFER_NO = "E52";

    public static final String EXCHANGE_RATE_NOT_FOUND = "E65";
    public static final String EXIST_REFERENCE_ERROR = "E87";
    public static final String EXTERNAL_BILLER_CONNECT_ERROR = "E57";

    public static final String FAILED_TRANSACTION = "G10";
    public static final String FCY_TRAN_NOT_ALLOWED = "E68";
    public static final String FOREIGN_CURRENCY_TRANSFER_NOT_ALLOWED = "E77";
    public static final String IDENTITY_NO_NOT_UNIQUE = "K18";
    public static final String INACTIVE_CARD = "E71";
    public static final String INBALANCE_ENTRIES = "E48";
    public static final String INCOMPLETE_BATCH_UPLOAD_POSTING = "E92";
    public static final String INCOMPLETE_SYSTEM_PARAMETER = "E66";
    public static final String INSUFFICIENT_BALANCE = "E45";
    public static final String INTERAFFILIATE_SEND_CCY_NOT_ALLOWED = "E90";
    public static final String INTERAFFILIATE_TRANSFER_TYPE_NOT_ALLOWED = "E91";
    public static final String INTERFACE_DB_ERROR = "EDB";
    public static final String INTERFACE_ERROR = "E04";

    public static final String INTERNAL_ACCOUNT_NOT_ALLOWED = "E02";
    public static final String INVALID_ACCOUNT = "E03";
    public static final String INVALID_AGENT_ACCOUNT = "K13";
    public static final String INVALID_AGENT_ACCOUNT_CLASS = "K10";
    public static final String INVALID_AGENT_ACCOUNT_CLASS2 = "G04";
    public static final String INVALID_AGENT_CODE = "K09";
    public static final String INVALID_AMOUNT_ENTERED = "K11";
    public static final String INVALID_BILL_REFERENCE_NO = "F01";
    public static final String INVALID_BILLER_OR_PRODUCT_CODE = "E55";

    public static final String INVALID_CUSTOMER_ID = "E14";
    public static final String INVALID_CUSTOMER_REF = "E58";
    public static final String INVALID_CUSTOMER_TOKEN = "G14";

    public static final String INVALID_EMAIL = "G11";
    public static final String INVALID_KYC = "K00";
    public static final String INVALID_MOBILE_MONEY_CODE = "K12";
    public static final String INVALID_PHONE_NO = "G03";
    public static final String INVALID_REQUEST = "E10";
    public static final String INVALID_SOURCE_IP = "G07";
    public static final String INVALID_THIRD_PARTY_AGENT = "G08";
    public static final String INVALID_TOKEN = "E08";
    public static final String INVALID_TOKEN_PAN = "K15";
    public static final String INVALID_TRANSFER_NO = "E51";
    public static final String INVALID_UPLOAD_USER = "E18";
    public static final String INVALID_USERID_OR_PASSWORD = "E99";

    public static final String LIMIT_LINE_EXPIRED = "E62";
    public static final String LOCAL_TO_FOREIGN_NOT_ALLOWED = "E83";
    public static final String MONTHLY_LIMIT_EXCEEDED = "E94";
    public static final String NO_CHARGE_DEFINED = "K14";
    public static final String NO_DATA_EXIST = "E74";
    public static final String NO_EXCHANGE_RATE = "K16";
    public static final String NO_RECORD_FOUND = "E50";
    public static final String NO_SETTING_FOUND = "K04";
    public static final String NO_SETTLEMENT_ACCOUNT = "E61";
    public static final String NO_TRANSACTION = "E49";
    public static final String PACKAGE_EXECUTION_ERROR = "D02";
    public static final String PAYMENT_ALREADY_EXIST = "K07";
    public static final String PAYMENT_NOT_ALLOWED = "K08";
    public static final String PENDING = "001";

    public static final String POOL_ACCOUNT_NOT_FOUND = "E54";
    public static final String POST_NO_CREDIT = "E47";
    public static final String POST_NO_DEBIT = "E46";
    public static final String RESTRICTION_ON_ACCOUNT = "E84";
    public static final String SAME_CR_DR_ACCOUNT = "E75";

    public static final String SERVICE_NOT_ALLOWED = "G13";
    public static final String SUCCESS = "000";

    public static final String THIRD_PARTY_SYSTEM_ERROR = "E73";
    public static final String TRANSACTION_AMOUNT_MUST_GREATER_THAN_ZERO = "E97";
    public static final String TRANSACTION_ERROR = "E12";
    public static final String TRANSACTION_EXISTS = "E23";
    public static final String TRANSACTION_LIMIT_EXCEEDED = "E80";
    public static final String TRANSACTION_TIMEOUT = "E11";
    public static final String TRANSFER_NOT_ALLOWED_FROM_CHANNEL = "E96";
    public static final String UNSUPPORTED_OPERATOR_TRAN = "E06";

    public static final String VALIDATION_FAIL = "G02";
    public static final String WEEKLY_LIMIT_EXCEEDED = "E93";
    public static final String WRONG_CREDIT_ACCOUNT = "E17";
    public static final String WRONG_DEBIT_ACCOUNT = "E16";
    public static final String YEARLY_LIMIT_EXCEEDED = "E95";

    public static final String SLRSA_INVALID_REQUEST = "800";
    public static final String SLRSA_INVALID_SOURCE = "820";
    public static final String SLRSA_ORDER_NOT_FOUND = "821";
    public static final String SLRSA_ORDER_IS_PAID = "822";
    public static final String SLRSA_ORDER_IS_CANCELLED = "823";
    public static final String SLRSA_ORDER_IS_EXPIRED = "824";
    public static final String SLRSA_API_ERROR = "100";

    public static final String CLIENT_NOT_FOUND = "C404";
    public static final String SYSTEM_INTERNAL_ERROR = "C500";
    public static final String AUTHENTICATION_FAILURE = "C001";

}
