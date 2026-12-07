package cn.itcast.modularcontacts;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

import cn.itcast.modularcontacts.model.ContactRecord;

public class ContactRecordTest {

    @Test
    public void addPhoneLine_deduplicatesIdenticalLinesFromJoinedNotes() {
        ContactRecord record = new ContactRecord(
                ContactRecord.RowType.SUMMARY,
                1L,
                "DemoUser",
                "ID #1",
                "分组：CS24-Demo",
                null,
                null
        );
        record.addPhoneLine("[手机] 138-0000-0001");
        record.addPhoneLine("[手机] 138-0000-0001");
        record.addPhoneLine("[校园短号] 660001");
        assertEquals(2, record.getPhoneLines().size());
    }
}
