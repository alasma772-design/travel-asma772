package com.example.travelaks;

import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AdminManageHotelsActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private final List<DocumentSnapshot> items = new ArrayList<>();
    private Adapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_manage);
        db = FirebaseFirestore.getInstance();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) getSupportActionBar().setTitle("Manage Hotels");
        toolbar.setNavigationOnClickListener(v -> finish());

        RecyclerView rv = findViewById(R.id.recycler_view);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new Adapter();
        rv.setAdapter(adapter);

        findViewById(R.id.fab_add).setOnClickListener(v -> showDialog(null));
        loadData();
    }

    private void loadData() {
        ProgressBar pb = findViewById(R.id.progress_bar);
        pb.setVisibility(View.VISIBLE);
        db.collection("hotels").get()
            .addOnSuccessListener(snap -> {
                pb.setVisibility(View.GONE);
                items.clear();
                items.addAll(snap.getDocuments());
                adapter.notifyDataSetChanged();
            })
            .addOnFailureListener(e -> { pb.setVisibility(View.GONE);
                Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show(); });
    }

    private void showDialog(DocumentSnapshot existing) {
        Context ctx = this;
        int pad = dpToPx(16);

        EditText etName     = field(ctx, "Name",              existing, "name");
        EditText etCity     = field(ctx, "City",              existing, "city");
        EditText etCityId   = field(ctx, "City ID (e.g. riyadh)", existing, "cityId");
        EditText etRating   = field(ctx, "Rating (0-5)",      existing, "rating");
        EditText etCategory = field(ctx, "Category",          existing, "category");
        EditText etPhone    = field(ctx, "Phone",             existing, "phone");
        EditText etDesc     = field(ctx, "Description",       existing, "description");
        EditText etImg      = field(ctx, "Image drawable",    existing, "imageUrl");
        EditText etPrice    = field(ctx, "Price per night",   existing, "pricePerNight");
        EditText etLat      = field(ctx, "Latitude",          existing, "latitude");
        EditText etLng      = field(ctx, "Longitude",         existing, "longitude");

        LinearLayout layout = new LinearLayout(ctx);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(pad, pad, pad, pad);
        for (EditText et : new EditText[]{etName, etCity, etCityId, etRating, etCategory, etPhone, etDesc, etImg, etPrice, etLat, etLng})
            layout.addView(et);

        ScrollView sv = new ScrollView(ctx);
        sv.addView(layout);
//يكون يروح اوتوماتكلي للمدينة المقصودة اوتوماتكلي
        new AlertDialog.Builder(ctx)
            .setTitle(existing == null ? "Add Hotel" : "Edit Hotel")
            .setView(sv)
            .setPositiveButton("Save", (d, w) -> {
                Map<String, Object> data = new HashMap<>();
                data.put("name",          etName.getText().toString().trim());
                data.put("city",          etCity.getText().toString().trim());
                data.put("cityId",        etCityId.getText().toString().trim());
                data.put("rating",        parseDouble(etRating));
                data.put("category",      etCategory.getText().toString().trim());
                data.put("phone",         etPhone.getText().toString().trim());
                data.put("description",   etDesc.getText().toString().trim());
                data.put("imageUrl",      etImg.getText().toString().trim());
                data.put("pricePerNight", parseDouble(etPrice));
                data.put("latitude",      parseDouble(etLat));
                data.put("longitude",     parseDouble(etLng));
                save("hotels", existing, data);
            })
            .setNegativeButton("Cancel", null).show();
    }

    private void save(String col, DocumentSnapshot existing, Map<String, Object> data) {
        if (existing == null) {
            db.collection(col).add(data)
                .addOnSuccessListener(r -> { Toast.makeText(this, "Added", Toast.LENGTH_SHORT).show(); loadData(); })
                .addOnFailureListener(e -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
        } else {
            db.collection(col).document(existing.getId()).update(data)
                .addOnSuccessListener(r -> { Toast.makeText(this, "Updated", Toast.LENGTH_SHORT).show(); loadData(); })
                .addOnFailureListener(e -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show());
        }
    }

    private void confirmDelete(DocumentSnapshot doc) {
        new AlertDialog.Builder(this)
            .setTitle("Delete Hotel")
            .setMessage("Delete \"" + doc.getString("name") + "\"?")
            .setPositiveButton("Delete", (d, w) ->
                db.collection("hotels").document(doc.getId()).delete()
                    .addOnSuccessListener(v -> { Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show(); loadData(); })
                    .addOnFailureListener(e -> Toast.makeText(this, e.getMessage(), Toast.LENGTH_LONG).show()))
            .setNegativeButton("Cancel", null).show();
    }

    private EditText field(Context ctx, String hint, DocumentSnapshot doc, String key) {
        EditText et = new EditText(ctx);
        et.setHint(hint);
        et.setPadding(16, 16, 16, 16);
        if (doc != null) { Object v = doc.get(key); et.setText(v != null ? v.toString() : ""); }
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dpToPx(8);
        et.setLayoutParams(lp);
        return et;
    }

    private double parseDouble(EditText et) {
        try { return Double.parseDouble(et.getText().toString().trim()); } catch (Exception e) { return 0; }
    }

    private int dpToPx(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    class Adapter extends RecyclerView.Adapter<Adapter.VH> {
        class VH extends RecyclerView.ViewHolder {
            TextView title, subtitle;
            VH(View v) {
                super(v);
                title    = v.findViewById(R.id.tv_row_title);
                subtitle = v.findViewById(R.id.tv_row_subtitle);
                v.findViewById(R.id.btn_edit).setOnClickListener(ev -> showDialog(items.get(getAdapterPosition())));
                v.findViewById(R.id.btn_delete).setOnClickListener(ev -> confirmDelete(items.get(getAdapterPosition())));
            }
        }
        @NonNull @Override public VH onCreateViewHolder(@NonNull ViewGroup p, int t) {
            return new VH(LayoutInflater.from(p.getContext()).inflate(R.layout.item_admin_row, p, false));
        }
        @Override public void onBindViewHolder(@NonNull VH h, int pos) {
            DocumentSnapshot d = items.get(pos);
            h.title.setText(d.getString("name"));
            h.subtitle.setText(d.getString("city") + " • " + d.getDouble("rating") + "★");
        }
        @Override public int getItemCount() { return items.size(); }
    }
}
