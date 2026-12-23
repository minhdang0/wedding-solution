package com.invitation.repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import com.invitation.base.exception.*;
import com.invitation.common.constant.TemplateStatus;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties={"spring.datasource.url=${WEDDING_TEST_URL}","app.admin.email=","app.admin.password="})
@EnabledIfEnvironmentVariable(named="WEDDING_TEST_URL",matches="jdbc:postgresql:.*")
@Transactional
class RepositoriesIntegrationTest {
    @Autowired ApplicationContext context;
    @Autowired JdbcTemplate jdbc;
    @Autowired TemplatesDao templates;
    @Autowired CardsDao cards;
    @Autowired CardDailyStatsDao daily;
    @Autowired CardCountersDao counters;
    @Autowired CardPublicationsDao publications;
    @Autowired OrdersDao orders;
    @Autowired PaymentsDao payments;
    @Autowired TemplateFavoritesDao favorites;

    private long id(String sql,Object... args) { return jdbc.queryForObject(sql,Long.class,args); }

    @Test
    void everyTableMapsAndSpecialTypesAndKeysPersist() throws Exception {
        long user=id("INSERT INTO users(email) VALUES ('dao@example.test') RETURNING id");
        long template=id("SELECT id FROM templates WHERE code='wek-xuan'");
        long version=id("SELECT current_version_id FROM templates WHERE id=?",template);
        TemplatesEntity updated=templates.findById(template);
        updated.setTags(new String[]{"Hoa, lá","Dấu \"nháy\"","a\\b",null,"NULL"});
        updated.setColors(new String[]{});
        updated.setBasePrice(new BigDecimal("123000"));
        updated.setStatus(TemplateStatus.ACTIVE);
        templates.update(updated);
        assertThat(templates.findById(template).getTags()).containsExactly("Hoa, lá","Dấu \"nháy\"","a\\b",null,"NULL");
        assertThat(templates.findById(template).getColors()).isEmpty();
        assertThat(updated.getUpdateCount()).isEqualTo(1);

        CardsEntity card=new CardsEntity();
        card.setOwnerId(user); card.setTemplateId(template); card.setTemplateVersionId(version);
        card.setWeddingData("{\"data\":{\"parent_name\":\"Ông Nguyễn Minh Hoàng\"}}");
        long cid=cards.insert(card);
        var first=cards.findById(cid);var stale=cards.findById(cid);
        assertThat(first.getWeddingData()).contains("Ông Nguyễn Minh Hoàng");
        assertThat(first.getSubdomain()).isNull();
        assertThat(first.getChangedValues()).isEmpty();
        first.setTitle("Tên thiệp");cards.update(first);
        stale.setTitle("Cũ");
        assertThatThrownBy(()->cards.update(stale)).isInstanceOf(LockFailureException.class);

        CardDailyStatsEntity stat=new CardDailyStatsEntity();
        stat.setCardId(cid);stat.setStatDate(LocalDate.of(2027,1,1));daily.insert(stat);
        stat=daily.findById(cid,LocalDate.of(2027,1,1));stat.setViews(3L);daily.update(stat);
        assertThat(stat.getUpdateCount()).isEqualTo(1);
        assertThat(daily.findByIdForUpdate(cid,stat.getStatDate(),1).getViews()).isEqualTo(3);
        var counter=counters.findById(cid);counter.setViewCount(3L);counters.update(counter);
        assertThat(counter.getUpdateCount()).isEqualTo(1);

        CardPublicationsEntity pub=new CardPublicationsEntity();pub.setCardId(cid);
        pub.setTemplateId(template);pub.setTemplateVersionId(version);pub.setPublicationNo(1);
        pub.setDataSnapshot(first.getWeddingData());long pid=publications.insert(pub);
        pub=publications.findById(pid);pub.setIsCurrent(false);publications.update(pub);
        assertThat(publications.findById(pid).getIsCurrent()).isFalse();

        OrdersEntity order=new OrdersEntity();order.setUserId(user);order.setCardId(cid);
        order.setOrderCode("dao-test");order.setAmount(new BigDecimal("123000"));
        long oid=orders.insert(order);order=orders.findById(oid);order.setStatus("CANCELLED");orders.update(order);
        assertThat(order.getUpdateCount()).isEqualTo(1);
        PaymentsEntity payment=new PaymentsEntity();payment.setOrderId(oid);payment.setPaymentRef("dao-ref");
        payment.setProvider("BANK");payment.setAmount(new BigDecimal("123000"));
        payment.setRawPayload("{\"message\":\"đã nhận\"}");long payid=payments.insert(payment);
        assertThat(payments.findById(payid).getRawPayload()).contains("đã nhận");

        TemplateFavoritesEntity fav=new TemplateFavoritesEntity();fav.setUserId(user);fav.setTemplateId(template);favorites.insert(fav);
        assertThat(favorites.findById(user,template).getTemplateId()).isEqualTo(template);
        favorites.remove(user,template);
        assertThatThrownBy(()->favorites.findById(user,template)).isInstanceOf(NotFoundException.class);
        favorites.insert(favWith(user,template));

        long uploadVersion=id("""
            INSERT INTO template_versions(template_id,version_no,storage_prefix,public_base_url)
            VALUES (?,99,'test-upload/','/test-upload/') RETURNING id
            """,template);
        jdbc.update("INSERT INTO template_files(version_id,path,storage_key) VALUES (?,'test.txt','test-key')",uploadVersion);
        jdbc.update("INSERT INTO media_assets(owner_id,card_id,storage_key,mime_type,size_bytes) VALUES (?,?,'media-test','image/webp',50)",user,cid);
        jdbc.update("INSERT INTO comments(card_id,guest_name,content) VALUES (?,'Khách','Chúc mừng')",cid);
        jdbc.update("INSERT INTO rsvps(card_id,guest_name,attending) VALUES (?,'Khách',true)",cid);
        jdbc.update("INSERT INTO card_guests(card_id,guest_name) VALUES (?,'Khách')",cid);
        jdbc.update("INSERT INTO card_view_events(card_id) VALUES (?)",cid);
        jdbc.update("INSERT INTO deployments(card_id,order_id) VALUES (?,?)",cid,oid);
        jdbc.update("INSERT INTO coupons(code,discount_type,value) VALUES ('TEST','FIXED',1000)");
        jdbc.update("INSERT INTO contact_messages(name,phone,message) VALUES ('Khách','0901234567','Tư vấn giúp tôi')");
        jdbc.update("""
            INSERT INTO order_requests(template_id,plan_id,groom_name,bride_name,wedding_date,
                ceremony_time,feast_time,venue,contact_name,phone,draft_data,template_version_id)
            SELECT ?,id,'Nam','Linh','2027-01-01','09:00','11:00','Hà Nội','Khách','0901234567','{}'::jsonb,?
            FROM plans WHERE code='basic'
            """,template,version);
        String[] tables={"users","templates","template_versions","template_files","cards","card_publications",
            "media_assets","comments","rsvps","card_counters","card_view_events","card_daily_stats","plans",
            "coupons","orders","payments","deployments","template_favorites","contact_messages","order_requests","order_cards","card_guests"};
        for(String table:tables) {
            String bean=Arrays.stream(table.split("_")).reduce("",(a,b)->a+b.substring(0,1).toUpperCase()+b.substring(1));
            Object dao=context.getBean(Class.forName("com.invitation.repository."+bean+"Dao"));
            var rows=(List<?>)dao.getClass().getMethod("query",String.class,Map.class).invoke(dao,"1=1",Map.of());
            assertThat(rows).as(table).isNotEmpty();
            for(Object row:rows)assertThat(((JdbcEntityBase)row).getChangedValues()).as(table+" mapping is clean").isEmpty();
            if(!table.equals("users")) {
                Object business=context.getBean(Class.forName("com.invitation.common.business."+bean+"Business"));
                var businessRows=(List<?>)business.getClass().getMethod("query",String.class,Map.class)
                    .invoke(business,"1=1",Map.of());
                assertThat(businessRows.size()).as(table+" Business transaction and mapping").isEqualTo(rows.size());
            }
        }
        daily.deleteLogical(cid,stat.getStatDate(),1);
        assertThatThrownBy(()->daily.findById(cid,LocalDate.of(2027,1,1))).isInstanceOf(NotFoundException.class);
    }
    private TemplateFavoritesEntity favWith(long user,long template) {
        var fav=new TemplateFavoritesEntity();fav.setUserId(user);fav.setTemplateId(template);return fav;
    }
}
