package com.ptithcm.newsbookmark_n3;

import static androidx.test.espresso.Espresso.onData;
import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.intent.Intents.intended;
import static androidx.test.espresso.intent.Intents.intending;
import static androidx.test.espresso.intent.matcher.IntentMatchers.hasComponent;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.isRoot;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;
import static androidx.test.espresso.matcher.RootMatchers.isPlatformPopup;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.anything;
import static org.hamcrest.Matchers.is;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.app.Activity;
import android.app.Instrumentation;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.View;
import android.widget.ListView;
import android.widget.Spinner;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentFactory;
import androidx.fragment.app.testing.FragmentScenario;
import androidx.lifecycle.Lifecycle;
import androidx.test.espresso.UiController;
import androidx.test.espresso.ViewAction;
import androidx.test.espresso.intent.Intents;
import androidx.test.espresso.util.TreeIterables;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import com.android.volley.Header;
import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.BaseHttpStack;
import com.android.volley.toolbox.HttpResponse;
import com.android.volley.toolbox.Volley;
import com.ptithcm.newsbookmark_n3.activity.DetailArticleActivity;
import com.ptithcm.newsbookmark_n3.fragment.HomeNewsFragment;
import com.ptithcm.newsbookmark_n3.model.BaiBao;

import org.hamcrest.Matcher;
import org.json.JSONArray;
import org.json.JSONObject;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

/** Kiểm thử giao diện thật và Volley thật, chỉ thay đường truyền HTTP bằng phản hồi có kiểm soát. */
@RunWith(AndroidJUnit4.class)
public class HomeNewsFlowTest {
    private static final String[] FEEDS = {
            "tin-moi-nhat.rss", "so-hoa.rss", "kinh-doanh.rss", "the-thao.rss", "giao-duc.rss"
    };
    private ScriptedHttpStack transport;
    private FragmentScenario<TestHomeNewsFragment> scenario;
    private boolean intentsInitialized;

    @Before
    public void prepareNetwork() {
        transport = new ScriptedHttpStack();
    }

    @After
    public void closeScenario() {
        if (scenario != null) {
            scenario.close();
        }
        transport.releaseAll();
        if (intentsInitialized) {
            Intents.release();
        }
    }

    @Test
    public void eachCategoryRequestsItsOwnFeedAndDisplaysTheReturnedArticle() throws Exception {
        transport.enqueue(0, Reply.ok(articleBody("Tin chuyên mục 0")));
        launchHome();
        awaitText("Tin chuyên mục 0");
        for (int category = 1; category < FEEDS.length; category++) {
            transport.enqueue(category, Reply.ok(articleBody("Tin chuyên mục " + category)));
            selectCategory(category);
            awaitText("Tin chuyên mục " + category);
        }
        assertEquals(5, transport.requestedFeeds.size());
        for (int category = 0; category < FEEDS.length; category++) {
            assertEquals("https://vnexpress.net/rss/" + FEEDS[category], transport.requestedFeeds.get(category));
        }
        onView(withId(R.id.txtDescription)).check(matches(withText("Tóm tắt bài viết & thông tin.")));
        onView(withId(R.id.txtPublished)).check(matches(withText("2026-12-03 10:30:00")));
    }

    @Test
    public void emptyAndMalformedFeedsShowTheirStatusAndCanBeRetried() throws Exception {
        transport.enqueue(0, Reply.ok("{\"status\":\"ok\",\"items\":[]}"));
        launchHome();
        awaitStatus(R.string.news_empty);

        transport.enqueue(0, Reply.ok("{\"status\":\"error\",\"message\":\"Unavailable\"}"));
        onView(withId(R.id.btnRetry)).perform(click());
        awaitStatus(R.string.news_data_error);

        transport.enqueue(0, Reply.ok("{invalid-json"));
        onView(withId(R.id.btnRetry)).perform(click());
        awaitStatus(R.string.news_data_error);

        transport.enqueue(0, Reply.ok(articleBody("Tin sau khi thử lại")));
        onView(withId(R.id.btnRetry)).perform(click());
        awaitText("Tin sau khi thử lại");
    }

    @Test
    public void connectionFailureAndRateLimitRecoverThroughRetry() throws Exception {
        transport.enqueue(0, Reply.connectionFailure());
        launchHome();
        awaitStatus(R.string.news_network_error);

        transport.enqueue(0, new Reply(429, "{\"status\":\"error\"}", false, false));
        onView(withId(R.id.btnRetry)).perform(click());
        awaitStatus(R.string.news_rate_limit);

        transport.enqueue(0, Reply.ok(articleBody("Đã kết nối lại")));
        onView(withId(R.id.btnRetry)).perform(click());
        awaitText("Đã kết nối lại");
    }

    @Test
    public void lateSuccessFromPreviousCategoryDoesNotReplaceTheCurrentNews() throws Exception {
        verifyLateResponseIgnored(200);
    }

    @Test
    public void lateErrorFromPreviousCategoryDoesNotHideTheCurrentNews() throws Exception {
        verifyLateResponseIgnored(500);
    }

    private void verifyLateResponseIgnored(int status) throws Exception {
        Reply oldResponse = new Reply(status, articleBody("Tin cũ"), true, false);
        transport.enqueue(0, oldResponse);
        launchHome();
        assertTrue("Yêu cầu đầu phải bắt đầu", oldResponse.started.await(10, TimeUnit.SECONDS));
        onView(withId(R.id.progressNews)).check(matches(isDisplayed()));

        transport.enqueue(1, Reply.ok(articleBody("Tin công nghệ mới")));
        selectCategory(1);
        awaitText("Tin công nghệ mới");
        oldResponse.release.countDown();
        assertTrue("Yêu cầu cũ phải kết thúc", oldResponse.finished.await(10, TimeUnit.SECONDS));
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        onView(withText("Tin công nghệ mới")).check(matches(isDisplayed()));
        scenario.onFragment(fragment -> {
            ListView listView = fragment.requireView().findViewById(R.id.lvNews);
            assertEquals(1, listView.getAdapter().getCount());
            assertEquals("Tin công nghệ mới", ((BaiBao) listView.getAdapter().getItem(0)).getTieuDe());
        });
    }

    @Test
    public void stoppingDuringLoadCancelsOldWorkAndLoadsAgainWhenReturning() throws Exception {
        Reply pending = new Reply(200, articleBody("Kết quả trước khi rời màn hình"), true, false);
        transport.enqueue(0, pending);
        launchHome();
        assertTrue(pending.started.await(10, TimeUnit.SECONDS));
        scenario.moveToState(Lifecycle.State.CREATED);
        transport.enqueue(0, Reply.ok(articleBody("Tin khi quay lại")));
        pending.release.countDown();
        scenario.moveToState(Lifecycle.State.RESUMED);
        awaitText("Tin khi quay lại");
        onView(withId(R.id.lvNews)).check(matches(isDisplayed()));
    }

    @Test
    public void selectedCategoryIsRestoredAfterRecreation() throws Exception {
        transport.enqueue(0, Reply.ok(articleBody("Tin ban đầu")));
        launchHome();
        awaitText("Tin ban đầu");
        transport.enqueue(3, Reply.ok(articleBody("Tin thể thao")));
        selectCategory(3);
        awaitText("Tin thể thao");

        transport.enqueue(3, Reply.ok(articleBody("Tin thể thao sau xoay")));
        scenario.recreate();
        awaitText("Tin thể thao sau xoay");
        scenario.onFragment(fragment -> {
            Spinner spinner = fragment.requireView().findViewById(R.id.spNewsCategory);
            assertEquals(3, spinner.getSelectedItemPosition());
        });
    }

    @Test
    @SuppressWarnings("deprecation")
    public void clickingArticleSendsTheSharedModelToTheDetailScreen() throws Exception {
        Intents.init();
        intentsInitialized = true;
        intending(hasComponent(DetailArticleActivity.class.getName()))
                .respondWith(new Instrumentation.ActivityResult(Activity.RESULT_CANCELED, null));
        transport.enqueue(0, Reply.ok(articleBody("Bài cần đọc")));
        launchHome();
        awaitText("Bài cần đọc");
        onData(anything()).inAdapterView(withId(R.id.lvNews)).atPosition(0).perform(click());
        intended(hasComponent(DetailArticleActivity.class.getName()));

        Intent detailIntent = null;
        for (Intent intent : Intents.getIntents()) {
            if (intent.getComponent() != null
                    && DetailArticleActivity.class.getName().equals(intent.getComponent().getClassName())) {
                detailIntent = intent;
            }
        }
        assertNotNull(detailIntent);
        BaiBao article = (BaiBao) detailIntent.getSerializableExtra(BaiBao.EXTRA_BAI_BAO);
        assertNotNull(article);
        assertEquals("Bài cần đọc", article.getTieuDe());
        assertEquals("https://vnexpress.net/bai-kiem-thu-123.html", article.getLinkBaiViet());
        assertEquals("Tóm tắt bài viết & thông tin.", article.getMoTa());
        assertEquals("2026-12-03 10:30:00", article.getNgayDang());
        assertEquals("", article.getLinkAnh());
        assertEquals(0, article.getId());
        assertEquals(0, article.getDanhMucId());
        onView(withId(R.id.lvNews)).check(matches(isDisplayed()));
    }

    private void launchHome() {
        FragmentFactory factory = new FragmentFactory() {
            @NonNull
            @Override
            public Fragment instantiate(@NonNull ClassLoader loader, @NonNull String className) {
                if (className.equals(TestHomeNewsFragment.class.getName())) {
                    return new TestHomeNewsFragment(transport);
                }
                return super.instantiate(loader, className);
            }
        };
        scenario = FragmentScenario.launchInContainer(TestHomeNewsFragment.class, null,
                R.style.Theme_NewsBookmark_N3, factory);
    }

    private void selectCategory(int position) {
        String label = InstrumentationRegistry.getInstrumentation().getTargetContext()
                .getResources().getStringArray(R.array.online_categories)[position];
        onView(withId(R.id.spNewsCategory)).perform(click());
        onData(is(label)).inRoot(isPlatformPopup()).perform(click());
    }

    private void awaitStatus(int stringId) {
        String message = InstrumentationRegistry.getInstrumentation().getTargetContext().getString(stringId);
        onView(isRoot()).perform(waitFor(allOf(withId(R.id.txtNewsStatus), withText(message), isDisplayed())));
        onView(withId(R.id.btnRetry)).check(matches(isDisplayed()));
    }

    private void awaitText(String text) {
        onView(isRoot()).perform(waitFor(allOf(withText(text), isDisplayed())));
    }

    private static ViewAction waitFor(Matcher<View> matcher) {
        return new ViewAction() {
            @Override
            public Matcher<View> getConstraints() { return isRoot(); }

            @Override
            public String getDescription() { return "Chờ giao diện: " + matcher; }

            @Override
            public void perform(UiController controller, View root) {
                long deadline = SystemClock.uptimeMillis() + 10000;
                do {
                    for (View child : TreeIterables.breadthFirstViewTraversal(root)) {
                        if (matcher.matches(child)) {
                            return;
                        }
                    }
                    controller.loopMainThreadForAtLeast(25);
                } while (SystemClock.uptimeMillis() < deadline);
                throw new AssertionError("Hết thời gian chờ " + matcher);
            }
        };
    }

    private static String articleBody(String title) throws Exception {
        JSONObject item = new JSONObject().put("title", title)
                .put("pubDate", "2026-12-03 10:30:00")
                .put("link", "https://vnexpress.net/bai-kiem-thu-123.html")
                .put("description", "<p>Tóm tắt bài viết &amp; thông tin.</p>");
        return new JSONObject().put("status", "ok").put("items", new JSONArray().put(item)).toString();
    }

    public static class TestHomeNewsFragment extends HomeNewsFragment {
        private final ScriptedHttpStack transport;

        public TestHomeNewsFragment(ScriptedHttpStack transport) {
            this.transport = transport;
        }

        @Override
        public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
            super.onViewCreated(view, savedInstanceState);
            // Host FragmentScenario không có padding của MainActivity. Giữ điều khiển ngoài thanh hệ thống.
            ViewCompat.setOnApplyWindowInsetsListener(view, (root, insets) -> {
                Insets safe = insets.getInsets(WindowInsetsCompat.Type.systemBars()
                        | WindowInsetsCompat.Type.displayCutout());
                root.setPadding(safe.left, safe.top, safe.right, safe.bottom);
                return insets;
            });
            ViewCompat.requestApplyInsets(view);
        }

        @Override
        protected RequestQueue createRequestQueue(Context context) {
            RequestQueue queue = Volley.newRequestQueue(context, transport);
            queue.addRequestFinishedListener(transport::onRequestFinished);
            return queue;
        }
    }

    private static class Reply {
        final int status;
        final String body;
        final boolean connectionFailure;
        final CountDownLatch started = new CountDownLatch(1);
        final CountDownLatch release;
        final CountDownLatch finished = new CountDownLatch(1);

        Reply(int status, String body, boolean delayed, boolean connectionFailure) {
            this.status = status;
            this.body = body;
            this.connectionFailure = connectionFailure;
            this.release = new CountDownLatch(delayed ? 1 : 0);
        }

        static Reply ok(String body) { return new Reply(200, body, false, false); }
        static Reply connectionFailure() { return new Reply(0, "", false, true); }
    }

    private static class ScriptedHttpStack extends BaseHttpStack {
        final Map<String, BlockingQueue<Reply>> replies = new ConcurrentHashMap<>();
        final Map<Request<?>, Reply> active = new ConcurrentHashMap<>();
        final List<String> requestedFeeds = Collections.synchronizedList(new ArrayList<>());
        final List<Reply> allReplies = new ArrayList<>();

        void enqueue(int category, Reply reply) {
            replies.computeIfAbsent(FEEDS[category], key -> new LinkedBlockingQueue<>()).add(reply);
            allReplies.add(reply);
        }

        @Override
        public HttpResponse executeRequest(Request<?> request, Map<String, String> headers) throws IOException {
            Uri uri = Uri.parse(request.getUrl());
            String rssUrl = uri.getQueryParameter("rss_url");
            String filename = rssUrl == null ? "" : Uri.parse(rssUrl).getLastPathSegment();
            BlockingQueue<Reply> queue = replies.get(filename);
            Reply reply = queue == null ? null : queue.poll();
            if (reply == null) {
                throw new IOException("Không có phản hồi kiểm thử cho " + rssUrl);
            }
            active.put(request, reply);
            requestedFeeds.add(rssUrl);
            reply.started.countDown();
            try {
                if (!reply.release.await(15, TimeUnit.SECONDS)) {
                    throw new IOException("Phản hồi kiểm thử chưa được giải phóng");
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                throw new IOException("Yêu cầu kiểm thử bị dừng", exception);
            }
            if (reply.connectionFailure) {
                throw new IOException("Mất kết nối được mô phỏng");
            }
            byte[] bytes = reply.body.getBytes(StandardCharsets.UTF_8);
            return new HttpResponse(reply.status,
                    Collections.singletonList(new Header("Content-Type", "application/json; charset=utf-8")),
                    bytes.length, new ByteArrayInputStream(bytes));
        }

        void onRequestFinished(Request<?> request) {
            Reply reply = active.remove(request);
            if (reply != null) {
                reply.finished.countDown();
            }
        }

        void releaseAll() {
            for (Reply reply : allReplies) {
                reply.release.countDown();
            }
        }
    }
}
