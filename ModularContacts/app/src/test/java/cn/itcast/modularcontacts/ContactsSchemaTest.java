package cn.itcast.modularcontacts;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import cn.itcast.modularcontacts.data.ContactsContractSchema;

public class ContactsSchemaTest {

    @Test
    public void authorityAndPaths_matchModularSpec() {
        assertEquals("cn.itcast.modularcontacts.provider", ContactsContractSchema.AUTHORITY);
        assertEquals("content://cn.itcast.modularcontacts.provider/contacts",
                ContactsContractSchema.URI_STR_CONTACTS);
        assertEquals("content://cn.itcast.modularcontacts.provider/phones",
                ContactsContractSchema.URI_STR_PHONES);
        assertEquals("content://cn.itcast.modularcontacts.provider/notes",
                ContactsContractSchema.URI_STR_NOTES);
        assertEquals("content://cn.itcast.modularcontacts.provider/contact_summary",
                ContactsContractSchema.URI_STR_CONTACT_SUMMARY);
        assertEquals("content://cn.itcast.modularcontacts.provider/contact_summary/3",
                ContactsContractSchema.uriStringForContactSummary(3L));
    }

    @Test
    public void foreignKeyColumn_matchesAcrossModularTables() {
        assertEquals("contact_id", ContactsContractSchema.Phones.COL_CONTACT_ID);
        assertEquals("contact_id", ContactsContractSchema.Notes.COL_CONTACT_ID);
    }
}
