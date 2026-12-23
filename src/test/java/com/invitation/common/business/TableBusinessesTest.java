package com.invitation.common.business;

import java.lang.reflect.*;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Stream;

import com.invitation.base.exception.*;
import com.invitation.common.constant.MessageIdEnum;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.dao.DataAccessResourceFailureException;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

class TableBusinessesTest {
    static Stream<String> tables() {
        return Stream.of("Templates","TemplateVersions","TemplateFiles","Cards","CardPublications",
            "Deployments","MediaAssets","Comments","Rsvps","CardGuests","CardCounters","CardViewEvents",
            "CardDailyStats","Plans","Coupons","Orders","Payments","OrderCards","OrderRequests",
            "ContactMessages","TemplateFavorites");
    }

    private Object[] args(Method method) throws Exception {
        Object[] args=new Object[method.getParameterCount()];
        Class<?>[] types=method.getParameterTypes();
        for(int i=0;i<args.length;i++) {
            Class<?> type=types[i];
            if(type==Long.class) args[i]=1L;
            else if(type==int.class) args[i]=0;
            else if(type==LocalDate.class) args[i]=LocalDate.of(2027,1,1);
            else if(type==String.class) args[i]="1=1";
            else if(type==Map.class) args[i]=Map.of();
            else args[i]=type.getConstructor().newInstance();
        }
        return args;
    }

    @ParameterizedTest
    @MethodSource("tables")
    void translatesEveryDeclaredDaoFailureAndPreservesCause(String table) throws Exception {
        Class<?> daoType=Class.forName("com.invitation.repository."+table+"Dao");
        Class<?> businessType=Class.forName("com.invitation.common.business."+table+"BusinessImpl");
        for(Method daoMethod:daoType.getMethods()) {
            String businessMethod=switch(daoMethod.getName()) {
                case "findById" -> "getById";
                case "findByIdForUpdate" -> "getLock";
                case "update" -> "save";
                default -> daoMethod.getName();
            };
            Method target=businessType.getMethod(businessMethod,daoMethod.getParameterTypes());
            for(Class<?> error:daoMethod.getExceptionTypes()) {
                Throwable cause=(Throwable)error.getConstructor(String.class,Object.class).newInstance("test",1L);
                Object dao=mock(daoType,invocation -> { throw cause; });
                Object business=businessType.getConstructor(daoType).newInstance(dao);
                try {
                    target.invoke(business,args(daoMethod));
                    fail(table+"."+businessMethod+" must translate "+error.getName());
                } catch(InvocationTargetException failure) {
                    assertThat(failure.getCause()).isInstanceOf(LogicException.class);
                    LogicException translated=(LogicException)failure.getCause();
                    MessageIdEnum expected=error==NotFoundException.class?MessageIdEnum.ERROR_DB_NOT_FOUND:
                        error==LockFailureException.class?MessageIdEnum.ERROR_STALE:MessageIdEnum.ERROR_DB_DUPLICATE;
                    assertThat(translated.getMessageId()).isEqualTo(expected);
                    assertThat(translated.getCause()).isSameAs(cause);
                }
            }
        }
    }

    @ParameterizedTest
    @MethodSource("tables")
    void queryDelegatesSqlAndValuesAndDoesNotHideSystemFailure(String table) throws Exception {
        Class<?> daoType=Class.forName("com.invitation.repository."+table+"Dao");
        Class<?> businessType=Class.forName("com.invitation.common.business."+table+"BusinessImpl");
        String sql="id=:id";
        Map<String,Object> params=Map.of("id",7L);
        List<Object> expected=List.of(new Object());
        Object dao=mock(daoType,invocation -> {
            assertThat(invocation.getArgument(0,Object.class)).isSameAs(sql);
            assertThat(invocation.getArgument(1,Object.class)).isSameAs(params);
            return expected;
        });
        Method query=businessType.getMethod("query",String.class,Map.class);
        Object business=businessType.getConstructor(daoType).newInstance(dao);
        assertThat(query.invoke(business,sql,params)).isSameAs(expected);
        var cause=new DataAccessResourceFailureException("Database unavailable");
        Object failedDao=mock(daoType,invocation -> { throw cause; });
        Object failedBusiness=businessType.getConstructor(daoType).newInstance(failedDao);
        assertThatThrownBy(()->query.invoke(failedBusiness,sql,params))
            .isInstanceOf(InvocationTargetException.class).hasCause(cause);
    }
}
