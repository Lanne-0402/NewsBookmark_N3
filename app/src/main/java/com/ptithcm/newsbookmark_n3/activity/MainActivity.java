package com.ptithcm.newsbookmark_n3.activity;

import android.os.Bundle;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.FragmentStatePagerAdapter;
import androidx.viewpager.widget.ViewPager;

import com.ptithcm.newsbookmark_n3.R;
import com.ptithcm.newsbookmark_n3.adapter.ViewPagerAdapter;
import com.ptithcm.newsbookmark_n3.sqlite.DbHelper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

@SuppressWarnings("deprecation")
public class MainActivity extends AppCompatActivity {
    private ViewPager viewPager;
    private BottomNavigationView bottomNavigation;
    private TextView txtPageTitle;
    private ViewPagerAdapter pagerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (view, insets) -> {
            Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                    | WindowInsetsCompat.Type.displayCutout());
            view.setPadding(safe.left, safe.top, safe.right, 0);
            return insets;
        });

        // Khởi tạo hai bảng chung ngay lần đầu vào ứng dụng.
        try (DbHelper dbHelper = new DbHelper(this)) {
            dbHelper.getWritableDatabase();
        }

        viewPager = findViewById(R.id.viewPager);
        // Khôi phục adapter trước khi FragmentManager dựng lại view của các trang.
        // Tránh việc ViewPager dựng một bộ mới rồi mới nhận trạng thái view cũ.
        viewPager.setSaveEnabled(false);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        txtPageTitle = findViewById(R.id.txtPageTitle);

        pagerAdapter = new ViewPagerAdapter(getSupportFragmentManager(),
                FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        if (savedInstanceState != null) {
            pagerAdapter.restoreState(savedInstanceState.getParcelable("pager_adapter"), getClassLoader());
        }
        viewPager.setAdapter(pagerAdapter);
        viewPager.setOffscreenPageLimit(2);
        viewPager.addOnPageChangeListener(new ViewPager.SimpleOnPageChangeListener() {
            @Override
            public void onPageSelected(int position) {
                updateSelectedPage(position);
            }
        });

        bottomNavigation.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.navHome) {
                viewPager.setCurrentItem(0);
            } else if (id == R.id.navBookmark) {
                viewPager.setCurrentItem(1);
            } else if (id == R.id.navCategory) {
                viewPager.setCurrentItem(2);
            }
            return true;
        });
        int page = savedInstanceState == null ? 0 : savedInstanceState.getInt("selected_page", 0);
        viewPager.setCurrentItem(page, false);
        updateSelectedPage(page);
    }

    private void updateSelectedPage(int position) {
        int[] menuIds = {R.id.navHome, R.id.navBookmark, R.id.navCategory};
        int[] titleIds = {R.string.home_title, R.string.bookmark_title, R.string.category_title};
        bottomNavigation.getMenu().findItem(menuIds[position]).setChecked(true);
        txtPageTitle.setText(titleIds[position]);
    }

    @Override
    protected void onRestoreInstanceState(Bundle savedInstanceState) {
        super.onRestoreInstanceState(savedInstanceState);
        updateSelectedPage(viewPager.getCurrentItem());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        outState.putParcelable("pager_adapter", pagerAdapter.saveState());
        outState.putInt("selected_page", viewPager.getCurrentItem());
        super.onSaveInstanceState(outState);
    }
}
