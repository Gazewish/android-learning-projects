package cn.itcast.modularcontacts;

import android.content.ContentResolver;
import android.content.ContentUris;
import android.content.ContentValues;
import android.database.Cursor;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import cn.itcast.modularcontacts.data.ContactsContractSchema;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Contacts;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Notes;
import cn.itcast.modularcontacts.data.ContactsContractSchema.Phones;
import cn.itcast.modularcontacts.data.ContactsContractSchema.SummaryColumns;
import cn.itcast.modularcontacts.model.ContactRecord;
import cn.itcast.modularcontacts.ui.ContactRecordAdapter;

/**
 * Main UI demonstrating modular contact tables linked by contact_id and queried via custom URIs.
 */
public class MainActivity extends AppCompatActivity {

    private ContentResolver resolver;
    private ContactRecordAdapter adapter;

    private TextView tvCountBadge;
    private TextView tvUriTableDesc;
    private TextView tvActiveUri;
    private EditText etLookupId;
    private View btnResetUri;
    private RecyclerView rvContacts;
    private View cardEmptyContacts;
    private TextView tvEmptyTitle;
    private TextView tvEmptyDesc;
    private ChipGroup chipGroupUri;

    private int activeChipId = R.id.chip_summary;
    private boolean suppressChipEvent = false;
    @Nullable
    private Long filterContactId = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        resolver = getContentResolver();
        bindViews();
        setupRecycler();
        setupListeners();
        loadActiveUri();
    }

    private void bindViews() {
        tvCountBadge = findViewById(R.id.tv_record_count_badge);
        tvUriTableDesc = findViewById(R.id.tv_uri_table_desc);
        tvActiveUri = findViewById(R.id.tv_active_uri);
        etLookupId = findViewById(R.id.et_lookup_id);
        btnResetUri = findViewById(R.id.btn_reset_uri);
        rvContacts = findViewById(R.id.rv_contacts);
        cardEmptyContacts = findViewById(R.id.card_empty_contacts);
        tvEmptyTitle = findViewById(R.id.tv_empty_contacts_title);
        tvEmptyDesc = findViewById(R.id.tv_empty_contacts_desc);
        chipGroupUri = findViewById(R.id.chip_group_uri);
    }

    private void setupRecycler() {
        adapter = new ContactRecordAdapter();
        rvContacts.setLayoutManager(new LinearLayoutManager(this));
        rvContacts.setAdapter(adapter);
    }

    private void setupListeners() {
        chipGroupUri.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (suppressChipEvent || checkedIds.isEmpty()) {
                return;
            }
            activeChipId = checkedIds.get(0);
            filterContactId = null;
            etLookupId.setError(null);
            etLookupId.setText("");
            btnResetUri.setVisibility(View.GONE);
            loadActiveUri();
        });

        findViewById(R.id.btn_query_by_id).setOnClickListener(v -> {
            String raw = etLookupId.getText() == null ? "" : etLookupId.getText().toString().trim();
            if (raw.isEmpty()) {
                etLookupId.setError("请输入要查询的联系人 ID");
                etLookupId.requestFocus();
                return;
            }
            try {
                long id = Long.parseLong(raw);
                if (id <= 0) {
                    etLookupId.setError("联系人 ID 必须为正整数");
                    etLookupId.requestFocus();
                    return;
                }
                etLookupId.setError(null);
                filterContactId = id;
                syncChipToSummary();
                btnResetUri.setVisibility(View.VISIBLE);
                loadSummaryByIdUri(id);
            } catch (NumberFormatException e) {
                etLookupId.setError("联系人 ID 格式无效");
                etLookupId.requestFocus();
            }
        });

        btnResetUri.setOnClickListener(v -> {
            filterContactId = null;
            etLookupId.setError(null);
            etLookupId.setText("");
            btnResetUri.setVisibility(View.GONE);
            loadActiveUri();
        });

        findViewById(R.id.btn_add_contact).setOnClickListener(v -> showAddContactBottomSheet());
    }

    private void syncChipToSummary() {
        if (activeChipId != R.id.chip_summary) {
            suppressChipEvent = true;
            activeChipId = R.id.chip_summary;
            chipGroupUri.check(R.id.chip_summary);
            suppressChipEvent = false;
        }
    }

    private void loadActiveUri() {
        if (filterContactId != null) {
            loadSummaryByIdUri(filterContactId);
            return;
        }
        if (activeChipId == R.id.chip_contacts) {
            loadContactsTableUri();
        } else if (activeChipId == R.id.chip_phones) {
            loadPhonesTableUri();
        } else if (activeChipId == R.id.chip_notes) {
            loadNotesTableUri();
        } else {
            loadSummaryAllUri();
        }
    }

    private void loadSummaryAllUri() {
        Uri uri = ContactsContractSchema.getContactSummaryUri();
        tvActiveUri.setText("/" + ContactsContractSchema.PATH_CONTACT_SUMMARY);
        tvUriTableDesc.setText("3表联合视图");
        List<ContactRecord> list = querySummaryRecords(uri);
        renderRecords(list, "联系人联合视图为空", "点击右下角新建联系人");
    }

    private void loadSummaryByIdUri(long contactId) {
        Uri uri = ContactsContractSchema.getContactSummaryUri(contactId);
        tvActiveUri.setText("/" + ContactsContractSchema.PATH_CONTACT_SUMMARY + "/" + contactId);
        tvUriTableDesc.setText("按 ID=# 关联查询");
        List<ContactRecord> list = querySummaryRecords(uri);
        renderRecords(list, "未找到 ID #" + contactId + " 的联系人", "请检查输入的 contact_id 或点击“全部”恢复");
    }

    private List<ContactRecord> querySummaryRecords(Uri uri) {
        Map<Long, ContactRecord> grouped = new LinkedHashMap<>();
        try (Cursor c = resolver.query(uri, null, null, null, null)) {
            if (c == null) {
                return Collections.emptyList();
            }
            int idxId = c.getColumnIndexOrThrow(SummaryColumns.COL_CONTACT_ID);
            int idxName = c.getColumnIndexOrThrow(SummaryColumns.COL_NAME);
            int idxDept = c.getColumnIndexOrThrow(SummaryColumns.COL_DEPARTMENT);
            int idxPhoneType = c.getColumnIndexOrThrow(SummaryColumns.COL_PHONE_TYPE);
            int idxPhoneNum = c.getColumnIndexOrThrow(SummaryColumns.COL_PHONE_NUMBER);
            int idxEmail = c.getColumnIndexOrThrow(SummaryColumns.COL_EMAIL);
            int idxRemark = c.getColumnIndexOrThrow(SummaryColumns.COL_REMARK);

            while (c.moveToNext()) {
                long contactId = c.getLong(idxId);
                ContactRecord record = grouped.get(contactId);
                if (record == null) {
                    String email = c.getString(idxEmail);
                    String remark = c.getString(idxRemark);
                    String extra = formatExtra(email, remark);
                    record = new ContactRecord(
                            ContactRecord.RowType.SUMMARY,
                            contactId,
                            c.getString(idxName),
                            "ID #" + contactId,
                            "分组：" + c.getString(idxDept),
                            null,
                            extra
                    );
                    grouped.put(contactId, record);
                }
                String phoneNumber = c.getString(idxPhoneNum);
                String phoneType = c.getString(idxPhoneType);
                if (phoneNumber != null && !phoneNumber.isEmpty()) {
                    record.addPhoneLine("[" + (phoneType == null ? "电话" : phoneType) + "] " + phoneNumber);
                }
            }
        }
        return new ArrayList<>(grouped.values());
    }

    private void loadContactsTableUri() {
        Uri uri = ContactsContractSchema.getContactsUri();
        tvActiveUri.setText("/" + ContactsContractSchema.PATH_CONTACTS);
        tvUriTableDesc.setText("基础表 contacts");
        List<ContactRecord> list = new ArrayList<>();
        try (Cursor c = resolver.query(uri, null, null, null, null)) {
            if (c != null) {
                int idxId = c.getColumnIndexOrThrow(Contacts.COL_ID);
                int idxName = c.getColumnIndexOrThrow(Contacts.COL_NAME);
                int idxDept = c.getColumnIndexOrThrow(Contacts.COL_DEPARTMENT);
                while (c.moveToNext()) {
                    long id = c.getLong(idxId);
                    list.add(new ContactRecord(
                            ContactRecord.RowType.CONTACT_TABLE,
                            id,
                            c.getString(idxName),
                            "_id = " + id,
                            "所属分组：" + c.getString(idxDept),
                            null,
                            "主表记录 · 可通过 contact_id=" + id + " 关联电话与备注表"
                    ));
                }
            }
        }
        renderRecords(list, "contacts 表暂无数据", "请先新建联系人");
    }

    private void loadPhonesTableUri() {
        Uri uri = ContactsContractSchema.getPhonesUri();
        tvActiveUri.setText("/" + ContactsContractSchema.PATH_PHONES);
        tvUriTableDesc.setText("号码表 phones");
        List<ContactRecord> list = new ArrayList<>();
        try (Cursor c = resolver.query(uri, null, null, null, null)) {
            if (c != null) {
                int idxId = c.getColumnIndexOrThrow(Phones.COL_ID);
                int idxContactId = c.getColumnIndexOrThrow(Phones.COL_CONTACT_ID);
                int idxType = c.getColumnIndexOrThrow(Phones.COL_PHONE_TYPE);
                int idxNum = c.getColumnIndexOrThrow(Phones.COL_PHONE_NUMBER);
                while (c.moveToNext()) {
                    long rowId = c.getLong(idxId);
                    long cid = c.getLong(idxContactId);
                    String type = c.getString(idxType);
                    String number = c.getString(idxNum);
                    list.add(new ContactRecord(
                            ContactRecord.RowType.PHONE_TABLE,
                            cid,
                            number,
                            "contact_id = " + cid,
                            "号码类型：" + type + "  ·  phones 表行 _id = " + rowId,
                            null,
                            "外键关联 contacts._id = " + cid
                    ));
                }
            }
        }
        renderRecords(list, "phones 表暂无数据", "请先新建联系人");
    }

    private void loadNotesTableUri() {
        Uri uri = ContactsContractSchema.getNotesUri();
        tvActiveUri.setText("/" + ContactsContractSchema.PATH_NOTES);
        tvUriTableDesc.setText("扩展表 contact_notes");
        List<ContactRecord> list = new ArrayList<>();
        try (Cursor c = resolver.query(uri, null, null, null, null)) {
            if (c != null) {
                int idxId = c.getColumnIndexOrThrow(Notes.COL_ID);
                int idxContactId = c.getColumnIndexOrThrow(Notes.COL_CONTACT_ID);
                int idxEmail = c.getColumnIndexOrThrow(Notes.COL_EMAIL);
                int idxRemark = c.getColumnIndexOrThrow(Notes.COL_REMARK);
                while (c.moveToNext()) {
                    long rowId = c.getLong(idxId);
                    long cid = c.getLong(idxContactId);
                    String email = c.getString(idxEmail);
                    String remark = c.getString(idxRemark);
                    list.add(new ContactRecord(
                            ContactRecord.RowType.NOTE_TABLE,
                            cid,
                            email == null || email.isEmpty() ? "未填写邮箱" : email,
                            "contact_id = " + cid,
                            "扩展表行 _id=" + rowId,
                            null,
                            remark == null || remark.isEmpty() ? "无备注" : "备注：" + remark
                    ));
                }
            }
        }
        renderRecords(list, "contact_notes 表暂无数据", "请先新建联系人");
    }

    private void renderRecords(List<ContactRecord> list, String emptyTitle, String emptyDesc) {
        adapter.submitList(list);
        tvCountBadge.setText(list.size() + " 条记录");
        boolean empty = list.isEmpty();
        rvContacts.setVisibility(empty ? View.GONE : View.VISIBLE);
        cardEmptyContacts.setVisibility(empty ? View.VISIBLE : View.GONE);
        if (empty) {
            tvEmptyTitle.setText(emptyTitle);
            tvEmptyDesc.setText(emptyDesc);
        }
    }

    private void showAddContactBottomSheet() {
        BottomSheetDialog sheet = new BottomSheetDialog(this);
        View view = LayoutInflater.from(this).inflate(R.layout.dialog_add_contact, null);
        sheet.setContentView(view);
        if (view.getParent() instanceof View) {
            ((View) view.getParent()).setBackgroundColor(Color.TRANSPARENT);
        }

        TextInputLayout tilName = view.findViewById(R.id.til_contact_name);
        TextInputLayout tilPhone = view.findViewById(R.id.til_contact_phone);
        TextInputEditText etName = view.findViewById(R.id.et_contact_name);
        TextInputEditText etDept = view.findViewById(R.id.et_contact_dept);
        TextInputEditText etType = view.findViewById(R.id.et_phone_type);
        TextInputEditText etPhone = view.findViewById(R.id.et_contact_phone);
        TextInputEditText etEmail = view.findViewById(R.id.et_contact_email);
        TextInputEditText etRemark = view.findViewById(R.id.et_contact_remark);

        view.findViewById(R.id.btn_sheet_close).setOnClickListener(v -> sheet.dismiss());
        view.findViewById(R.id.btn_sheet_save_contact).setOnClickListener(v -> {
            tilName.setError(null);
            tilPhone.setError(null);

            String name = textOf(etName);
            String dept = textOf(etDept);
            String phoneType = textOf(etType);
            String phone = textOf(etPhone);
            String email = textOf(etEmail);
            String remark = textOf(etRemark);

            if (name.isEmpty()) {
                tilName.setError("请输入联系人姓名");
                return;
            }
            if (phone.isEmpty()) {
                tilPhone.setError("请输入电话号码");
                return;
            }

            ContentValues contactCv = new ContentValues();
            contactCv.put(Contacts.COL_NAME, name);
            contactCv.put(Contacts.COL_DEPARTMENT, dept.isEmpty() ? "默认分组" : dept);
            Uri insertedUri = resolver.insert(ContactsContractSchema.getContactsUri(), contactCv);
            if (insertedUri == null) {
                Toast.makeText(this, "写入 contacts 表失败", Toast.LENGTH_SHORT).show();
                return;
            }
            long newContactId = ContentUris.parseId(insertedUri);

            ContentValues phoneCv = new ContentValues();
            phoneCv.put(Phones.COL_CONTACT_ID, newContactId);
            phoneCv.put(Phones.COL_PHONE_TYPE, phoneType.isEmpty() ? "手机" : phoneType);
            phoneCv.put(Phones.COL_PHONE_NUMBER, phone);
            resolver.insert(ContactsContractSchema.getPhonesUri(), phoneCv);

            ContentValues noteCv = new ContentValues();
            noteCv.put(Notes.COL_CONTACT_ID, newContactId);
            noteCv.put(Notes.COL_EMAIL, email);
            noteCv.put(Notes.COL_REMARK, remark.isEmpty() ? "通过界面分表写入" : remark);
            resolver.insert(ContactsContractSchema.getNotesUri(), noteCv);

            Toast.makeText(this, "已分表写入联系人 ID #" + newContactId, Toast.LENGTH_SHORT).show();
            filterContactId = null;
            btnResetUri.setVisibility(View.GONE);
            loadActiveUri();
            sheet.dismiss();
        });
        sheet.show();
    }

    private String formatExtra(@Nullable String email, @Nullable String remark) {
        StringBuilder sb = new StringBuilder();
        if (email != null && !email.trim().isEmpty()) {
            sb.append("邮箱：").append(email.trim());
        }
        if (remark != null && !remark.trim().isEmpty()) {
            if (sb.length() > 0) {
                sb.append("  ·  ");
            }
            sb.append(remark.trim());
        }
        return sb.toString();
    }

    private String textOf(TextInputEditText editText) {
        return editText.getText() == null ? "" : editText.getText().toString().trim();
    }
}
