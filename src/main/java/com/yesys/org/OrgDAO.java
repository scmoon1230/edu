package com.yesys.org;

import java.util.List;
import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;

public class OrgDAO {

	// 개수
	public int getCount(OrgDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(OrgMapper.class).selectOrgCount(search);
		}
	}

	// 목록
	public List<OrgDTO> getList(OrgDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(OrgMapper.class).selectOrgList(page);
		}
	}

    public int createNextYear(String year, String nextYear, String userId) {
        java.util.Map<String, String> params = java.util.Map.of("year", year, "nextYear", nextYear, "userId", userId);
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(false)) {
            Integer count = session.selectOne("com.yesys.org.OrgMapper.countOrgForYear", params);
            if (count == null || count == 0) throw new IllegalStateException("올해 부서 정보가 없어 내년 부서를 생성할 수 없습니다.");
            try {
                session.delete("com.yesys.org.OrgMapper.deleteOrgForYear", java.util.Map.of("year", nextYear));
                int copied = session.insert("com.yesys.org.OrgMapper.copyOrgForYear", params);
                if (copied == 0) throw new IllegalStateException("올해 부서 정보가 없어 내년 부서를 생성할 수 없습니다.");
                session.commit();
                return copied;
            } catch (RuntimeException error) { session.rollback(); throw error; }
        }
    }

    public List<String> getYears() {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.selectList("com.yesys.org.OrgMapper.treeYears");
        }
    }

	// 상세
	public OrgDTO getDetail(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(OrgMapper.class).selectOrgDetail(id);
		}
	}

	public OrgDTO getDetail(String id, String year) {
        if (id == null || id.isBlank() || year == null || year.isBlank()) return null;
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.selectOne("com.yesys.org.OrgMapper.selectOrgByYear", java.util.Map.of("id", id, "year", year));
        }
    }
    // 등록
	public void insert(OrgDTO org) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(OrgMapper.class).insertOrg(org);
		}
	}

	// 수정
	public void update(OrgDTO org) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(OrgMapper.class).updateOrg(org);
		}
	}

	// 삭제
	public void delete(OrgDTO org) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(OrgMapper.class).deleteOrg(org);
		}
	}
}