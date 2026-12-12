package com.sheng.heritagenexus;

import com.sheng.heritagenexus.service.knowledge.KnowledgeService;
import org.springframework.web.client.RestTemplate;
import org.springframework.test.web.client.MockRestServiceServer;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.*;
import com.sheng.heritagenexus.mapper.ActivityMapper;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sheng.heritagenexus.common.auth.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:heritage_test;MODE=MySQL;DATABASE_TO_LOWER=TRUE;NON_KEYWORDS=USER,DAY,TIME;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "ai.api-key=mock-only", "app.activity.schedule-enabled=false", "app.cache.enabled=false",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "jwt.secret=test-only-signing-key-with-no-external-use"
})
@AutoConfigureMockMvc
class HeritageNexusApplicationTests {
    @Autowired KnowledgeService knowledge;
    @Autowired MockMvc mvc;
    @Autowired JwtUtil jwt;
    @Autowired JdbcTemplate db;
    @Autowired ActivityMapper activities;
    @Autowired PasswordEncoder encoder;
    @Autowired ObjectMapper json;
    private String user;
    private String admin;

    @BeforeEach
    void prepare() throws Exception {
        user = jwt.generateToken(7L, "visitor", "USER");
        admin = jwt.generateToken(1L, "manager", "ADMIN");
        try (var connection = db.getDataSource().getConnection()) {
            if (!connection.getMetaData().getURL().startsWith("jdbc:h2:mem:")) {
                throw new IllegalStateException("Tests require the isolated in-memory data source");
            }
        }
        db.execute("drop table if exists enroll, activity, user, evaluate, collect, promote, operation_log, heritage, news");
        knowledge.invalidate();
        db.execute("create table operation_log(id bigint auto_increment primary key, admin_id bigint, username varchar, module varchar, action varchar, success boolean, duration_ms bigint, created_at datetime)");
        db.execute("create table heritage(id int primary key, name varchar, introduce varchar, content varchar)");
        db.execute("create table news(id int primary key, title varchar, introduce varchar, content varchar)");
        db.execute("create table user(id int primary key, username varchar, password varchar, name varchar, role varchar)");
        db.execute("create table activity(id int auto_increment primary key, name varchar, status varchar, num int, start_time datetime, end_time datetime, img varchar, introduce varchar, content varchar)");
        db.execute("create table collect(id int auto_increment primary key, user_id int, activity_id int, time datetime, unique(user_id,activity_id))");
        db.execute("create table evaluate(id int auto_increment primary key, user_id int, activity_id int, content varchar, time datetime)");
        db.execute("create table promote(id int primary key, title varchar, views int)");
        db.execute("create table enroll(id int auto_increment primary key, activity_id int, user_id int, status varchar, reason varchar, time varchar, name varchar, phone varchar)");
        db.update("insert into activity(id, name, status, num) values (2, '剪纸', '报名中', 0)");
    }

    @Test
    void noGeneratedLoginAccount(@Autowired org.springframework.context.ApplicationContext context) {
        assertEquals(0, context.getBeansOfType(UserDetailsService.class).size());
    }

    @Test
    void loginProducesUsableToken() throws Exception {
        db.update("insert into user values (7, 'visitor', ?, '访客', 'USER')", encoder.encode("test-only"));
        var response = mvc.perform(post("/auth/login").contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"userName":"visitor","passWord":"test-only","role":"USER"}
                        """))
                .andExpect(status().isOk()).andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.name").value("访客"))
                .andExpect(jsonPath("$.data.passWord").doesNotExist()).andReturn().getResponse();
        String token = json.readTree(response.getContentAsByteArray()).at("/data/token").asText();
        mvc.perform(get("/activity/popular").header("token", token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data[0].id").value(2));
    }

    @Test
    void authorizationAndCors() throws Exception {
        mvc.perform(options("/auth/login").header("Origin", "http://localhost:5173")
                .header("Access-Control-Request-Method", "POST")
                .header("Access-Control-Request-Headers", "token,content-type"))
                .andExpect(status().isOk()).andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"));
        mvc.perform(get("/enroll/selectPage")).andExpect(status().isUnauthorized());
        mvc.perform(get("/activity/popular").header("token", "expired")).andExpect(status().isUnauthorized());
        mvc.perform(put("/enroll/update").header("token", user)).andExpect(status().isForbidden());
        mvc.perform(delete("/feedback/delete/batch").header("token", user)).andExpect(status().isForbidden());
        mvc.perform(get("/selectLine").header("token", user)).andExpect(status().isForbidden());
    }

    @Test
    void onlyOwnerCanCancelAndReapply() throws Exception {
        String body = """
                {"activityId":2,"userId":999,"status":"审核通过","name":"测试","phone":"12345678"}
                """;
        for (int expected : new int[]{200, 409}) {
            mvc.perform(post("/enroll/add").header("token", user).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(jsonPath("$.code").value(expected));
        }
        db.update("insert into enroll(activity_id,user_id,status) values(2,8,'待审核')");
        mvc.perform(get("/enroll/selectPage?userId=8").header("token", user))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].userId").value(7))
                .andExpect(jsonPath("$.data.list[0].status").value("待审核"));
        mvc.perform(put("/enroll/cancel/2").header("token", user)).andExpect(jsonPath("$.code").value(409));
        mvc.perform(put("/enroll/cancel/1").header("token", user)).andExpect(jsonPath("$.code").value(200));
        mvc.perform(post("/enroll/add").header("token", user).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    void repeatedApprovalAndDeletionKeepCountsConsistent() throws Exception {
        db.update("insert into enroll(activity_id,user_id,status) values(2,7,'待审核'),(2,8,'审核通过')");
        for (int expected : new int[]{200, 409}) {
            mvc.perform(put("/enroll/update").header("token", admin).contentType(MediaType.APPLICATION_JSON)
                            .content("""
                            {"id":1,"activityId":9,"status":"审核通过"}
                            """)).andExpect(jsonPath("$.code").value(expected));
            assertEquals(2, db.queryForObject("select num from activity where id=2", Integer.class));
        }
        mvc.perform(delete("/enroll/delete/1").header("token", admin)).andExpect(jsonPath("$.code").value(200));
        assertEquals(1, db.queryForObject("select num from activity where id=2", Integer.class));
        mvc.perform(delete("/enroll/delete/batch").header("token", admin)
                .contentType(MediaType.APPLICATION_JSON).content("[2]")).andExpect(jsonPath("$.code").value(200));
        assertEquals(0, db.queryForObject("select num from activity where id=2", Integer.class));
    }

    @Test
    void onlySevenCalendarDaysAreCounted() throws Exception {
        LocalDate today = LocalDate.now();
        for (LocalDate date : new LocalDate[]{today, today.minusDays(6), today.minusDays(7), today.minusYears(1)}) {
            db.update("insert into enroll(time,status) values(?,'待审核')", date + " 10:15:30");
        }
        mvc.perform(get("/selectLine").header("token", admin))
                .andExpect(jsonPath("$.data.date.length()").value(7))
                .andExpect(jsonPath("$.data.count[0]").value(1))
                .andExpect(jsonPath("$.data.count[1]").value(0))
                .andExpect(jsonPath("$.data.count[6]").value(1));
    }

    @Test
    void closedActivitiesRejectNewEnrollments() throws Exception {
        db.update("update activity set end_time='2020-01-01 00:00:00' where id=2");
        mvc.perform(post("/enroll/add").header("token", user).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"activityId":2}
                        """)).andExpect(jsonPath("$.code").value(409));
        assertEquals(0, db.queryForObject("select count(*) from enroll", Integer.class));
    }

    @Test
    void profileUpdateIsOwnerOnly() throws Exception {
        mvc.perform(put("/user/update").header("token", user).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"id":8,"userName":"visitor","name":"test"}
                        """)).andExpect(status().isForbidden());
    }

    @Test
    void homeCardsAreLimitedAndOrdered() throws Exception {
        for (int id = 3; id <= 20; id++) {
            db.update("insert into activity(id,num) values(?,?)", id, id);
        }
        mvc.perform(get("/activity/popular").header("token", user))
                .andExpect(jsonPath("$.data.length()").value(12))
                .andExpect(jsonPath("$.data[0].id").value(20))
                .andExpect(jsonPath("$.data[11].id").value(9));
    }

    @Test
    void pageBoundsAndTimeFormat() throws Exception {
        for (String query : List.of("pageSize=101", "pageSize=0", "pageNum=0", "pageNum=abc")) {
            mvc.perform(get("/activity/selectPage?" + query).header("token", user))
                    .andExpect(jsonPath("$.code").value(400));
        }
        db.update("update activity set start_time='2030-02-01 09:00:00' where id=2");
        mvc.perform(get("/activity/selectPage").header("token", user))
                .andExpect(jsonPath("$.data.pageSize").value(10))
                .andExpect(jsonPath("$.data.list[0].startTime").value("2030-02-01 09:00:00"));
    }

    @Test
    void scheduleOnlyAdvancesOpenActivities() throws Exception {
        var now = LocalDateTime.now().withNano(0);
        db.update("insert into activity(id,status,start_time,end_time) values(3,'报名中',?,?),(4,'进行中',?,?),(5,'已结束',?,?)",
                now, now.plusHours(1), now.minusHours(1), now, now, now.plusHours(1));
        assertEquals(2, activities.advanceStatus(now));
        assertEquals(0, activities.advanceStatus(now));
        assertEquals(List.of("进行中","已结束","已结束"), db.queryForList(
                "select status from activity where id >= 3 order by id", String.class));
        db.update("update activity set status='报名中' where id=3");
        mvc.perform(post("/enroll/add").header("token", user).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"activityId":3,"name":"甲","phone":"12345678"}
                        """)).andExpect(jsonPath("$.code").value(409));
    }

    @Test
    void activityRejectsInvalidRangeAndAcceptsFrontendDates() throws Exception {
        String body = """
                {"name":"体验","startTime":"2099-01-02 11:00:00","endTime":"2099-01-02 10:00:00"}
                """;
        mvc.perform(post("/activity/add").header("token", admin).contentType(MediaType.APPLICATION_JSON)
                .content(body)).andExpect(jsonPath("$.code").value(400));
        mvc.perform(post("/activity/add").header("token", admin).contentType(MediaType.APPLICATION_JSON)
                .content(body.replace("10:00", "12:00"))).andExpect(jsonPath("$.code").value(200));
        assertEquals("报名中", db.queryForObject("select status from activity where name='体验'",String.class));
    }

    private int submit(String path, String body) throws Exception {
        var result = mvc.perform(post(path).header("token", user).contentType(MediaType.APPLICATION_JSON)
                .content(body)).andReturn();
        return json.readTree(result.getResponse().getContentAsByteArray()).get("code").asInt();
    }

    private List<Integer> race(String path, String body) throws Exception {
        var gate = new CyclicBarrier(2);
        Callable<Integer> action = () -> {
            gate.await(5, TimeUnit.SECONDS);
            return submit(path, body);
        };
        try (var pool = Executors.newFixedThreadPool(2)) {
            var first = pool.submit(action);
            var second = pool.submit(action);
            return java.util.stream.Stream.of(first.get(10, TimeUnit.SECONDS), second.get(10, TimeUnit.SECONDS)).sorted().toList();
        }
    }

    @Test
    void reviewsRequireApprovalAndRejectConcurrentDuplicates() throws Exception {
        String body = """
                {"activityId":2,"content":"好评","userId":999}
                """;
        assertEquals(400, submit("/evaluate/add", body.replace("好评", " ")));
        assertEquals(409, submit("/evaluate/add", body));
        db.update("insert into enroll(activity_id,user_id,status) values(2,7,'待审核')");
        assertEquals(409, submit("/evaluate/add", body));
        db.update("update enroll set status='审核通过'");
        assertEquals(List.of(200,409), race("/evaluate/add", body));
        assertEquals(7, db.queryForObject("select user_id from evaluate", Integer.class));
        mvc.perform(put("/evaluate/update").header("token", user).contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"id":1,"activityId":999,"content":"修改后"}
                        """)).andExpect(jsonPath("$.code").value(200));
        assertEquals(2, db.queryForObject("select activity_id from evaluate", Integer.class));
    }

    @Test
    void concurrentRegistrationAndFavoriteToggle() throws Exception {
        String body = """
                {"activityId":2,"name":"甲","phone":"12345678"}
                """;
        assertEquals(List.of(200,409), race("/enroll/add", body));
        assertEquals(1, db.queryForObject("select count(*) from enroll",Integer.class));
        assertEquals(List.of(200,200), race("/collect/add", body));
        assertEquals(0, db.queryForObject("select count(*) from collect", Integer.class));
        assertEquals(404, submit("/collect/add", body.replace(":2,",":99,")));
    }

    @Test
    void videoRankingIsLimitedAndDoesNotReturnVideos() throws Exception {
        for (int i=1; i<=14; i++) db.update("insert into promote(id,title,views) values(?,?,?)",i,"视频"+i,i);
        mvc.perform(get("/promote/popular").header("token", user))
                .andExpect(jsonPath("$.data.length()").value(10))
                .andExpect(jsonPath("$.data[0].id").value(14))
                .andExpect(jsonPath("$.data[9].id").value(5))
                .andExpect(jsonPath("$.data[0].video").doesNotExist());
    }

    @Test
    void operatorHistoryTracksBothOutcomesAndIsAdminOnly() throws Exception {
        mvc.perform(post("/activity/add").header("token", admin).contentType(MediaType.APPLICATION_JSON)
                        .content("{\"name\":\"不会记录的请求正文\"}"))
                .andExpect(jsonPath("$.code").value(400));
        mvc.perform(delete("/activity/delete/2").header("token", admin))
                .andExpect(jsonPath("$.code").value(200));
        mvc.perform(get("/operationLog/selectPage").header("token", user)).andExpect(status().isForbidden());
        mvc.perform(get("/operationLog/selectPage").header("token", admin).param("pageSize", "1"))
                .andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.list[0].username").value("manager"))
                .andExpect(jsonPath("$.data.list[0].action").value("删除"))
                .andExpect(jsonPath("$.data.list[0].success").value(true))
                .andExpect(jsonPath("$.data.list[0].durationMs").isNumber());
        mvc.perform(get("/operationLog/selectPage").header("token", admin)
                        .param("keyword","活动").param("success","false"))
                .andExpect(jsonPath("$.data.total").value(1))
                .andExpect(jsonPath("$.data.list[0].action").value("新增"))
                .andExpect(content().string(not(containsString("不会记录的请求正文"))));
    }

    @Test
    void profileConversionPreservesCredentialsAndDoesNotAuditVisitors() throws Exception {
        db.update("insert into user values (7,'visitor','original','旧名','USER')");
        mvc.perform(put("/user/update").header("token", user).contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {"id":7,"name":"新名","userName":"changed","passWord":"replace"}
                            """))
                .andExpect(jsonPath("$.code").value(200));
        assertEquals(1, db.queryForObject("select count(*) from user where username='visitor' and password='original' and name='新名'", Integer.class));
        assertEquals(0, db.queryForObject("select count(*) from operation_log", Integer.class));
    }

    @Test
    void searchUsesCleanPassagesAndLiveAvailability() {
        db.update("insert into heritage values(10,'蔚县剪纸','河北','<script>hidden</script><p>点染技法</p>')");
        db.update("insert into news values(11,'剪纸展览',null,'非遗传承')");
        var results = knowledge.retrieve("介绍蔚县剪纸").sources();
        assertEquals(2, results.size());
        assertEquals("蔚县剪纸", results.get(0).title());
        assertEquals("河北 点染技法", results.get(0).excerpt());
        assertEquals(0, knowledge.retrieve("量子引力").sources().size());
        var now = LocalDateTime.now();
        db.update("update activity set start_time=?,end_time=?", now.plusDays(1), now.plusDays(2));
        assertEquals("activity", knowledge.retrieve("想学习剪纸，有什么推荐的活动").sources().get(0).kind());
        assertEquals(1, knowledge.retrieve("当前正在开放报名的活动有哪些？").sources().size());
        db.update("update activity set status='已结束'");
        assertEquals(0, knowledge.retrieve("有哪些可以报名的活动").sources().size());
        var closed = knowledge.retrieve("有剪纸活动可以报名吗");
        assertTrue(closed.noMatchingActivity());
        assertEquals(2, closed.sources().size());
        db.update("update activity set status='报名中', start_time=?", now.minusDays(1));
        assertEquals(0, knowledge.retrieve("最近有哪些可以报名的活动").sources().size());
    }

    @Test
    void streamedAnswerIncludesRetrievedEvidenceAndNeverExposesReasoning(@Autowired RestTemplate rest) throws Exception {
        mvc.perform(post("/aiChat/stream")).andExpect(status().isUnauthorized());
        db.update("insert into heritage values(10,'蔚县剪纸','河北','彩色点染')");
        var original = rest.getRequestFactory();
        var provider = MockRestServiceServer.bindTo(rest).build();
        try {
            provider.expect(contentRequest("彩色点染", true)).andRespond(withSuccess("""
                    data: {"choices":[{"delta":{"reasoning_content":"private"}}]}

                    data: {"choices":[{"delta":{"content":"点染"}}]}

                    data: {"choices":[{"delta":{"content":"技法 [1]"}}]}

                    data: [DONE]

                    """, MediaType.TEXT_EVENT_STREAM));
            provider.expect(contentRequest("彩色点染", false)).andRespond(withSuccess("""
                    {"choices":[{"message":{"content":"传统技艺"}}]}
                    """, MediaType.APPLICATION_JSON));
            String body = "{\"prompt\":\"介绍蔚县剪纸\"}";
            var result = mvc.perform(post("/aiChat/stream").header("token", user)
                            .contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(request().asyncStarted()).andReturn();
            result.getAsyncResult(5000);
            String events = result.getResponse().getContentAsString(java.nio.charset.StandardCharsets.UTF_8);
            org.hamcrest.MatcherAssert.assertThat(events, org.hamcrest.Matchers.stringContainsInOrder(
                    "event:sources", "蔚县剪纸", "event:delta", "点染", "event:delta", "技法 [1]", "event:done"));
            org.hamcrest.MatcherAssert.assertThat(events, not(containsString("private")));
            mvc.perform(post("/aiChat").header("token", user).contentType(MediaType.APPLICATION_JSON).content(body))
                    .andExpect(jsonPath("$.choices[0].message.content").value("传统技艺"))
                    .andExpect(jsonPath("$.sources[0].id").value(10));
            provider.verify();
        } finally {
            rest.setRequestFactory(original);
        }
    }

    private org.springframework.test.web.client.RequestMatcher contentRequest(String text, boolean stream) {
        return request -> {
            var body = json.readTree(((org.springframework.mock.http.client.MockClientHttpRequest) request).getBodyAsBytes());
            assertEquals(stream, body.get("stream").asBoolean());
            org.hamcrest.MatcherAssert.assertThat(body.at("/messages/1/content").asText(), containsString(text));
        };
    }

    @Test
    void deletingNewsInvalidatesTheIndex() throws Exception {
        db.update("insert into news values(18,'昆曲展演',null,'昆曲')");
        assertEquals(1, knowledge.retrieve("昆曲").sources().size());
        mvc.perform(delete("/news/delete/18").header("token", admin)).andExpect(jsonPath("$.code").value(200));
        assertEquals(0, knowledge.retrieve("昆曲").sources().size());
    }
}
