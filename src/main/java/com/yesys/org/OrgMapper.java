package com.yesys.org;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface OrgMapper {

	int selectOrgCount(OrgDTO parameter);

	List<OrgDTO> selectOrgList(OrgDTO parameter);

	OrgDTO selectOrgDetail(String parameter);

	int insertOrg(OrgDTO parameter);

	int updateOrg(OrgDTO parameter);

	int deleteOrg(OrgDTO parameter);
}
