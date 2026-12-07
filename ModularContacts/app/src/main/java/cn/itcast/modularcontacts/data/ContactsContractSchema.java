package cn.itcast.modularcontacts.data;

import android.net.Uri;

/**
 * Contract defining modular contact tables, foreign-key columns, and custom ContentProvider URIs.
 */
public final class ContactsContractSchema {

    public static final String AUTHORITY = "cn.itcast.modularcontacts.provider";
    public static final String PATH_CONTACTS = "contacts";
    public static final String PATH_PHONES = "phones";
    public static final String PATH_NOTES = "notes";
    public static final String PATH_CONTACT_SUMMARY = "contact_summary";

    public static final String URI_STR_CONTACTS = "content://" + AUTHORITY + "/" + PATH_CONTACTS;
    public static final String URI_STR_PHONES = "content://" + AUTHORITY + "/" + PATH_PHONES;
    public static final String URI_STR_NOTES = "content://" + AUTHORITY + "/" + PATH_NOTES;
    public static final String URI_STR_CONTACT_SUMMARY = "content://" + AUTHORITY + "/" + PATH_CONTACT_SUMMARY;

    private ContactsContractSchema() {}

    public static String uriStringForContactSummary(long contactId) {
        return URI_STR_CONTACT_SUMMARY + "/" + contactId;
    }

    public static Uri getContactsUri() {
        return Uri.parse(URI_STR_CONTACTS);
    }

    public static Uri getPhonesUri() {
        return Uri.parse(URI_STR_PHONES);
    }

    public static Uri getNotesUri() {
        return Uri.parse(URI_STR_NOTES);
    }

    public static Uri getContactSummaryUri() {
        return Uri.parse(URI_STR_CONTACT_SUMMARY);
    }

    public static Uri getContactSummaryUri(long contactId) {
        return Uri.parse(uriStringForContactSummary(contactId));
    }

    public static final class Contacts {
        public static final String TABLE = "contacts";
        public static final String COL_ID = "_id";
        public static final String COL_NAME = "name";
        public static final String COL_DEPARTMENT = "department";
    }

    public static final class Phones {
        public static final String TABLE = "phones";
        public static final String COL_ID = "_id";
        public static final String COL_CONTACT_ID = "contact_id";
        public static final String COL_PHONE_TYPE = "phone_type";
        public static final String COL_PHONE_NUMBER = "phone_number";
    }

    public static final class Notes {
        public static final String TABLE = "contact_notes";
        public static final String COL_ID = "_id";
        public static final String COL_CONTACT_ID = "contact_id";
        public static final String COL_EMAIL = "email";
        public static final String COL_REMARK = "remark";
    }

    public static final class SummaryColumns {
        public static final String COL_CONTACT_ID = "contact_id";
        public static final String COL_NAME = "name";
        public static final String COL_DEPARTMENT = "department";
        public static final String COL_PHONE_TYPE = "phone_type";
        public static final String COL_PHONE_NUMBER = "phone_number";
        public static final String COL_EMAIL = "email";
        public static final String COL_REMARK = "remark";
    }
}
