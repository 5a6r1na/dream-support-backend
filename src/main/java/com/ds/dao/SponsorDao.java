package com.ds.dao;

import com.ds.dao.entity.SponsorEntity;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface SponsorDao {

    /**
     * [READ]: Query all ACTIVE sponsor projects.
     */
    @Select("""
            SELECT ID,
                   NAME,
                   ORGANIZATION,
                   TYPE,
                   URL,
                   MEMO,
                   FILEPATH
              FROM SPONSOR
             WHERE 1 = 1
               AND STATUS = 'ACTIVE'
            """)
    List<SponsorEntity> getActiveSponsors();


    /**
     * [READ]: Get sponsor project detail by sponsor ID
     */
    @Select("""
        SELECT ID,
               NAME,
               ORGANIZATION,
               TYPE,
               URL,
               MEMO,
               FILEPATH
          FROM SPONSOR
         WHERE ID = #{sponsorId}
           AND STATUS = 'ACTIVE'
        """)
    SponsorEntity getSponsorDetailById(@Param("sponsorId") Long sponsorId);



    /**
     * [CREATE]: Create new sponsor detail
     */
    @Select("""
            INSERT INTO SPONSOR (
                NAME,
                ORGANIZATION,
                TYPE,
                URL,
                MEMO
            ) VALUES (
                #{sponsor.name},
                #{sponsor.organization},
                #{sponsor.type},
                #{sponsor.url},
                #{sponsor.memo}
            ) RETURNING *
            """)
    @Options(useGeneratedKeys = true, keyProperty = "sponsor.id")
    SponsorEntity createSponsorDetail(@Param("sponsor") SponsorEntity sponsorEntity);


    /**
     * [UPDATE]: Update sponsor profile data by sponsor ID
     */
    @Update("""
        UPDATE SPONSOR
           SET FILEPATH = #{sponsor.filepath}
         WHERE ID = #{sponsor.id}
           AND STATUS = 'ACTIVE'
        """)
    public void updateSponsorFilePath(@Param("sponsor") SponsorEntity sponsorEntity);


    /**
     * [UPDATE]: Update sponsor profile data by sponsor ID
     */
    @Update("""
        UPDATE SPONSOR
           SET NAME = #{sponsor.name},
               ORGANIZATION = #{sponsor.organization},
               TYPE = #{sponsor.type},
               URL = #{sponsor.url},
               MEMO = #{sponsor.memo}
         WHERE ID = #{sponsor.id}
           AND STATUS = 'ACTIVE'
        """)
    public void updateSponsorDetail(@Param("sponsor") SponsorEntity sponsorEntity);


    /**
     * [DELETE]: Expires sponsor project detail by sponsor ID
     */
    @Update("<script>"
            + "UPDATE SPONSOR \r\n"
            + "   SET STATUS = 'EXPIRE' \r\n"
            + " WHERE ID IN \r\n"
            + "   <foreach item='item' index='index' collection='ids' open='(' separator=',' close=')'> \r\n"
            + "      #{item} \r\n"
            + "   </foreach> \r\n"
            + "</script>")
    public void deleteSponsorProjects(@Param("ids") List<Long> sponsorIds);


    /**
     * [READ]: Get all sponsor success rate
     */
    @Select("""
            SELECT sp.ID,
                   sp.NAME,
                   sp.ORGANIZATION,
                   sp.TYPE,
                   sp.URL,
                   sp.MEMO,
                   sp.FILEPATH,
                   sr.case_type,
                   sr.success_rate
            FROM sponsor sp
            LEFT JOIN sponsor_success_rate sr
                   ON sp.ID = sr.sponsor_id
                  AND sr.case_type = (
                      SELECT case_type
                      FROM case_entity
                      WHERE id = #{caseId}
                  )
            ORDER BY sr.success_rate DESC NULLS LAST
            """)
    List<SponsorEntity> querySponsorSuccessRate(@Param("caseId") Long caseId);

}

