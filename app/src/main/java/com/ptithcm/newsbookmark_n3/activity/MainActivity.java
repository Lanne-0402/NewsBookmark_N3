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

        viewPager = findViewById(R.id.viewPager);
        bottomNavigation = findViewById(R.id.bottomNavigation);
        txtPageTitle = findViewById(R.id.txtPageTitle);

        pagerAdapter = new ViewPagerAdapter(getSupportFragmentManager(), FragmentStatePagerAdapter.BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setOffscreenPageLimit(2);

        viewPager.addOnPageChangeListener(new ViewPager.SimpleOnPageChangeListener() {
            @Override
            public void onPageSelected(int position) {
                if (position == 0) {
                    bottomNavigation.getMenu().findItem(R.id.navHome).setChecked(true);
                    txtPageTitle.setText(R.string.home_title);
                } else if (position == 1) {
                    bottomNavigation.getMenu().findItem(R.id.navBookmark).setChecked(true);
                    txtPageTitle.setText(R.string.bookmark_title);
                } else if (position == 2) {
                    bottomNavigation.getMenu().findItem(R.id.navCategory).setChecked(true);
                    txtPageTitle.setText(R.string.category_title);
                }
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
    }
}
