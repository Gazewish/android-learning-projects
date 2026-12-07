package cn.itcast.modularcontacts;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import cn.itcast.modularcontacts.data.ContactsContractSchema;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Contacts;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Notes;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Phones;
import cn.itcast.modularcontacts.data.ContactsContractSchema.SummaryColumns;

@RunWith(AndroidJUnit4.class)
public class ModularContactProviderTest {

    private ContentResolver resolver;

    @Before
    public void setUp() {
        resolver = InstrumentationRegistry.getInstrumentation().getTargetContext().getContentResolver();
    }

    @Test
    public void seededTablesAndSummaryUri_returnModularLinkedRows() {
        try (Cursor c = resolver.query(ContactsContractSchema.getContactsUri(), null, null, null, null)) {
            assertNotNull(c);
            assertTrue(c.getCount() >= 5);
        }
        try (Cursor p = resolver.query(ContactsContractSchema.getPhonesUri(), null, null, null, null)) {
            assertNotNull(p);
            assertTrue(p.getCount() >= 5);
        }
        try (Cursor n = resolver.query(ContactsContractSchema.getNotesUri(), null, null, null, null)) {
            assertNotNull(n);
            assertTrue(n.getCount() >= 5);
        }
        try (Cursor s = resolver.query(ContactsContractSchema.getContactSummaryUri(), null, null, null, null)) {
            assertNotNull(s);
            assertTrue(s.getCount() >= 5);
        }
    }

    @Test
    public void modularInsertAndSingleIdSummaryQuery_linkByContactId() {
        ContentValues contactCv = new ContentValues();
        contactCv.put(Contacts.COL_NAME, "测试联调员");
        contactCv.put(Contacts.COL_DEPARTMENT, "验证分组");
        Uri insertedContact = resolver.insert(ContactsContractSchema.getContactsUri(), contactCv);
        assertNotNull(insertedContact);
        long contactId = ContentUris.parseId(insertedContact);
        assertTrue(contactId > 0);

        ContentValues phoneCv1 = new ContentValues();
        phoneCv1.put(Phones.COL_CONTACT_ID, contactId);
        phoneCv1.put(Phones.COL_PHONE_TYPE, "手机");
        phoneCv1.put(Phones.COL_PHONE_NUMBER, "138-0000-1111");
        assertNotNull(resolver.insert(ContactsContractSchema.getPhonesUri(), phoneCv1));

        ContentValues phoneCv2 = new ContentValues();
        phoneCv2.put(Phones.COL_CONTACT_ID, contactId);
        phoneCv2.put(Phones.COL_PHONE_TYPE, "工作");
        phoneCv2.put(Phones.COL_PHONE_NUMBER, "025-1234-5678");
        assertNotNull(resolver.insert(ContactsContractSchema.getPhonesUri(), phoneCv2));

        ContentValues noteCv = new ContentValues();
        noteCv.put(Notes.COL_CONTACT_ID, contactId);
        noteCv.put(Notes.COL_EMAIL, "test@cs.edu.cn");
        noteCv.put(Notes.COL_REMARK, "双号码测试");
        assertNotNull(resolver.insert(ContactsContractSchema.getNotesUri(), noteCv));

        try (Cursor one = resolver.query(
                ContactsContractSchema.getContactSummaryUri(contactId),
                null, null, null, null)) {
            assertNotNull(one);
            assertEquals(2, one.getCount());
            int idxName = one.getColumnIndexOrThrow(SummaryColumns.COL_NAME);
            int idxPhone = one.getColumnIndexOrThrow(SummaryColumns.COL_PHONE_NUMBER);
            assertTrue(one.moveToFirst());
            assertEquals("测试联调员", one.getString(idxName));
            assertEquals("138-0000-1111", one.getString(idxPhone));
        }

        try (Cursor missing = resolver.query(
                ContactsContractSchema.getContactSummaryUri(999999L),
                null, null, null, null)) {
            assertNotNull(missing);
            assertEquals(0, missing.getCount());
        }

        int deleted = resolver.delete(ContactsContractSchema.getContactsUri(),
                Contacts.COL_ID + "=?", new String[]{String.valueOf(contactId)});
        assertEquals(1, deleted);
    }
}
