package com.ptithcm.newsbookmark_n3.adapter;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentStatePagerAdapter;

import com.ptithcm.newsbookmark_n3.fragment.BookmarkFragment;
import com.ptithcm.newsbookmark_n3.fragment.CategoryFragment;
import com.ptithcm.newsbookmark_n3.fragment.HomeNewsFragment;

@SuppressWarnings("deprecation")
public class ViewPagerAdapter extends FragmentStatePagerAdapter {
    public ViewPagerAdapter(@NonNull FragmentManager fm, int behavior) {
        super(fm, behavior);
    }

    @NonNull
    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case 1: return new BookmarkFragment();
            case 2: return new CategoryFragment();
            default: return new HomeNewsFragment();
        }
    }

    @Override
    public int getCount() {
        return 3;
    }
}
