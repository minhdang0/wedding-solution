package com.invitation.repository;

import java.math.BigDecimal;
import java.util.Map;

import com.invitation.api.facade.HomeFacade;
import com.invitation.api.dto.HomeTemplateDto;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataAccessException;
import org.springframework.dao.EmptyResultDataAccessException;
import org.springframework.dao.IncorrectResultSizeDataAccessException;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(properties={"spring.datasource.url=${WEDDING_TEST_URL}","app.admin.email=","app.admin.password="})
@EnabledIfEnvironmentVariable(named="WEDDING_TEST_URL",matches="jdbc:postgresql:.*")
@Transactional
class QueryDaoIntegrationTest {
    @Autowired QueryDao dao;
    @Autowired HomeFacade home;
    @Autowired JdbcTemplate jdbc;
    private final RowMapper<String> text = (rs, row) -> rs.getString("value");

    @Test
    void namedParametersAndCardinalityAndScalarNull() {
        String value = "Ông Nguyễn Minh Hoàng ' OR 1=1 --";
        assertThat(dao.query("SELECT CAST(:value AS text) AS value",Map.of("value",value),text))
            .containsExactly(value);
        assertThat(dao.queryOne("SELECT 'x' AS value WHERE false",Map.of(),text)).isEmpty();
        assertThat(dao.queryOne("SELECT 'x' AS value",Map.of(),text)).contains("x");
        assertThatThrownBy(()->dao.queryOne("SELECT 'x' AS value FROM generate_series(1,2)",Map.of(),text))
            .isInstanceOf(IncorrectResultSizeDataAccessException.class);
        assertThat(dao.queryForScalar("SELECT EXISTS(SELECT 1 WHERE false)",Map.of(),Boolean.class)).isFalse();
        assertThat(dao.queryForScalar("SELECT COUNT(*) FROM generate_series(1,3)",Map.of(),Long.class)).isEqualTo(3);
        assertThat(dao.queryForScalar("SELECT NULL::text",Map.of(),String.class)).isNull();
        assertThatThrownBy(()->dao.queryForScalar("SELECT 1 WHERE false",Map.of(),Integer.class))
            .isInstanceOf(EmptyResultDataAccessException.class);
        assertThat(dao.queryForList("SELECT 7 AS id, 'Thiệp' AS name",Map.of()))
            .containsExactly(Map.of("id",7,"name","Thiệp"));
        assertThat(dao.query("SELECT 'x' AS value WHERE false",Map.of(),text)).isEmpty();
    }

    @Test
    void homeMapsAliasesArraysAndJsonAndFiltersHiddenTemplates() throws Exception {
        var rows=home.getTemplateOutStanding();
        assertThat(rows).hasSize(6);
        for(var row:rows) {
            assertThat(row.getCode()).isNotBlank();
            assertThat(row.getPoster()).isNotBlank();
            assertThat(row.getPrice()).isGreaterThanOrEqualTo(BigDecimal.ZERO);
            assertThat(row.getTags()).isNotNull();
            assertThat(row.getColors()).isNotNull();
            assertThat(row.getFeatures()).isNotNull();
            assertThat(row.getPreview().isObject()).isTrue();
            assertThat(row.getEntryFile()).isEqualTo("index.html");
        }
        Long hidden=rows.get(0).getId();
        jdbc.update("UPDATE templates SET status='HIDDEN' WHERE id=?",hidden);
        assertThat(home.getTemplateOutStanding()).noneMatch(t->hidden.equals(t.getId()));
        jdbc.update("UPDATE templates SET status='HIDDEN'");
        assertThat(home.getTemplateOutStanding()).isEmpty();
    }

    @Test
    void automaticDtoMappingSupportsNullParamsAndNamedParameters() {
        var emptyValues=dao.queryForList("SELECT NULL::jsonb AS preview, NULL::text[] AS tags",null,HomeTemplateDto.class);
        assertThat(emptyValues).hasSize(1);
        assertThat(emptyValues.get(0).getPreview()).isNull();
        assertThat(emptyValues.get(0).getTags()).isNull();
        var rows=dao.queryForList("SELECT CAST(:url AS text) AS public_base_url, ARRAY['Hoa, lá','Đỏ']::text[] AS colors",
            Map.of("url","/mau-thiep/"),HomeTemplateDto.class);
        assertThat(rows.get(0).getPublicBaseUrl()).isEqualTo("/mau-thiep/");
        assertThat(rows.get(0).getColors()).containsExactly("Hoa, lá","Đỏ");
        assertThat(dao.queryForList("SELECT 1 AS id WHERE false",null,HomeTemplateDto.class)).isEmpty();
        assertThat(dao.queryForScalar("SELECT 7",null,Integer.class)).isEqualTo(7);
        assertThat(dao.queryForList("SELECT 7 AS id",null)).containsExactly(Map.of("id",7));
    }

    @Test
    void databaseFailureIsNotChangedToBusinessError() {
        assertThatThrownBy(()->dao.query("SELECT * FROM missing_query_dao_table",Map.of(),text))
            .isInstanceOf(DataAccessException.class);
    }
}
