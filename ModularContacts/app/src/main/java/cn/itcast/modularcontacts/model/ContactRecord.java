package cn.itcast.modularcontacts.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Display model representing either a joined contact summary or a single modular table row.
 */
public class ContactRecord {

    public enum RowType {
        SUMMARY,
        CONTACT_TABLE,
        PHONE_TABLE,
        NOTE_TABLE
    }

    private final RowType rowType;
    private final long contactId;
    private final String primaryTitle;
    private final String badgeText;
    private final String subtitle;
    private final List<String> phoneLines;
    private final String extraText;

    public ContactRecord(
            RowType rowType,
            long contactId,
            String primaryTitle,
            String badgeText,
            String subtitle,
            List<String> phoneLines,
            String extraText
    ) {
        this.rowType = rowType;
        this.contactId = contactId;
        this.primaryTitle = primaryTitle;
        this.badgeText = badgeText;
        this.subtitle = subtitle;
        this.phoneLines = phoneLines == null ? new ArrayList<>() : new ArrayList<>(phoneLines);
        this.extraText = extraText;
    }

    public RowType getRowType() {
        return rowType;
    }

    public long getContactId() {
        return contactId;
    }

    public String getPrimaryTitle() {
        return primaryTitle;
    }

    public String getBadgeText() {
        return badgeText;
    }

    public String getSubtitle() {
        return subtitle;
    }

    public List<String> getPhoneLines() {
        return Collections.unmodifiableList(phoneLines);
    }

    public void addPhoneLine(String phoneLine) {
        if (phoneLine != null && !phoneLine.trim().isEmpty() && !phoneLines.contains(phoneLine)) {
            phoneLines.add(phoneLine);
        }
    }

    public String getExtraText() {
        return extraText;
    }
}
