package com.ds.dao;

import com.ds.dao.entity.CaseEntity;
import com.ds.dao.entity.CaseHistoryEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface CaseDao {

    /**
     * [READ]: Query all ACTIVE cases
     */
    @Select("""
            SELECT ID,
                   FULL_NAME,
                   CASE_TYPE
              FROM CASE_ENTITY
             WHERE 1 = 1
               AND STATUS = 'ACTIVE'
               ORDER BY ID
            """)
    List<CaseEntity> getActiveCases();


    /**
     * [READ]: Get case profile by case ID
     */
    @Select("""
        SELECT ID,
               LAST_NAME,
               FIRST_NAME,
               FULL_NAME,
               GENDER,
               BIRTH_YEAR,
               BIRTH_YEAR_ROC,
               BIRTH_MONTH,
               BIRTH_DAY,
               MOBILE_NUM,
               LANDLINE_NUM,
               OFFICE_NUM,
               RESIDENCE,
               CASE_TYPE
          FROM CASE_ENTITY
         WHERE ID = #{id}
           AND STATUS = 'ACTIVE'
        """)
    CaseEntity getCaseProfileById(@Param("id") Long id);


    /**
     * [CREATE]: Create new case profile
     */
    @Select("""
            INSERT INTO CASE_ENTITY (
                LAST_NAME,
                FIRST_NAME,
                FULL_NAME,
                CASE_TYPE
            ) VALUES (
                #{case.lastName},
                #{case.firstName},
                #{case.fullName},
                #{case.caseType}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "case.id")
    public void createCaseProfile(@Param("case") CaseEntity caseEntity);


    /**
     * [UPDATE]: Update case profile data by case ID
     */
    @Update("""
        UPDATE CASE_ENTITY
           SET LAST_NAME = #{case.lastName},
               FIRST_NAME = #{case.firstName},
               FULL_NAME = #{case.fullName},
               GENDER = #{case.gender},
               BIRTH_YEAR = #{case.birthYear},
               BIRTH_YEAR_ROC = #{case.birthYearROC},
               BIRTH_MONTH = #{case.birthMonth},
               BIRTH_DAY = #{case.birthDay},
               MOBILE_NUM = #{case.mobileNum},
               LANDLINE_NUM = #{case.landlineNum},
               OFFICE_NUM = #{case.officeNum},
               RESIDENCE = #{case.residence},
               CASE_TYPE = #{case.caseType}
         WHERE ID = #{case.id}
           AND STATUS = 'ACTIVE'
        """)
    public void updateCaseProfile(@Param("case") CaseEntity caseEntity);


    /**
     * [DELETE]: Expires case profile of specific case id.
     */
    @Update("""
            UPDATE CASE_ENTITY
               SET STATUS = 'EXPIRE'
             WHERE 1 = 1
               AND ID = #{chartId}
        """)
    public void deleteCaseProfile(
            @Param("chartId") Long chartId
    );

    /**
     * [READ]: Get case background by case ID
     */
    @Select("""
        SELECT ID,
               FAMILY_INCOME,
               INCOME_SOURCE,
               COHABITANTS,
               HEALTH_STATUS,
               SITUATION_DESCRIPTION,
               NEEDS,
               TREATMENT
          FROM CASE_ENTITY
         WHERE ID = #{id}
           AND STATUS = 'ACTIVE'
        """)
    CaseEntity getCaseBackgroundById(@Param("id") Long id);

    /**
     * [UPDATE]: Update case background data by case ID
     */
    @Update("""
        UPDATE CASE_ENTITY
           SET FAMILY_INCOME = #{case.familyIncome},
               INCOME_SOURCE = #{case.incomeSource},
               COHABITANTS = #{case.cohabitants},
               HEALTH_STATUS = #{case.healthStatus},
               SITUATION_DESCRIPTION = #{case.situationDescription},
               NEEDS = #{case.needs},
               TREATMENT = #{case.treatment}
         WHERE ID = #{case.id}
           AND STATUS = 'ACTIVE'
        """)
    public void updateCaseBackground(@Param("case") CaseEntity caseEntity);


    /**
     * [CREATE]: Create new case history
     */
    @Select("""
            INSERT INTO CASE_HISTORY (
                CASE_ID,
                SPONSOR_ID,
                APPLY_TIME,
                RESULT
            ) VALUES (
                #{case.caseId},
                #{case.sponsorId},
                #{case.applyTime},
                #{case.result}
            )
            """)
    @Options(useGeneratedKeys = true, keyProperty = "case.id")
    public void createCaseHistory(@Param("case") CaseHistoryEntity caseHistoryEntity);


    /**
     * [READ]: Get case history by case ID
     */
    @Select("""
            SELECT ch.ID,
                   ch.CASE_ID,
                   ch.SPONSOR_ID,
                   sp.NAME AS SPONSOR_NAME,
                   sp.TYPE AS SPONSOR_TYPE,
                   ch.APPLY_TIME,
                   ch.RESULT
              FROM CASE_HISTORY ch
              JOIN CASE_ENTITY ce
                ON ch.CASE_ID = ce.ID
              JOIN SPONSOR sp
                ON ch.SPONSOR_ID = sp.ID
             WHERE ch.CASE_ID = #{caseId}
               AND ce.STATUS = 'ACTIVE'
               AND ch.STATUS = 'ACTIVE'
            """)
    List<CaseHistoryEntity> getCaseHistoryByCaseId(@Param("caseId") Long caseId);


    /**
     * [DELETE]: Expires sponsor project detail by sponsor ID
     */
    @Update("<script>"
            + "UPDATE CASE_HISTORY \r\n"
            + "   SET STATUS = 'EXPIRE' \r\n"
            + " WHERE ID IN \r\n"
            + "   <foreach item='item' index='index' collection='ids' open='(' separator=',' close=')'> \r\n"
            + "      #{item} \r\n"
            + "   </foreach> \r\n"
            + "</script>")
    public void deleteCaseHistories(@Param("ids") List<Long> historyIds);
}

