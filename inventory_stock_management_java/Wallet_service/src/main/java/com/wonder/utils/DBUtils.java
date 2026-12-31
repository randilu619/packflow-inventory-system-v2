package com.wonder.utils;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


import org.apache.ibatis.session.SqlSession;
import org.mybatis.spring.SqlSessionTemplate;
import org.mybatis.spring.SqlSessionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.wonder.common.utils.StringUtils;
import com.wonder.admin.domain.vo.KeyValuePair;

import lombok.extern.slf4j.Slf4j;

@Component
@Slf4j
public class DBUtils {
	
	private static final String PREFIX_LOG = "【自定义DB工具】";
 
	@Autowired
	private SqlSessionTemplate sqlSessionTemplate;
	
	public List<Map<String, Object>> excuteQuerySql(String sql){
		log.info(PREFIX_LOG+"执行查询sql:"+sql);
		List<Map<String, Object>> list = new ArrayList<Map<String,Object>>();
		PreparedStatement pst = null;
		SqlSession session = getSqlSession();
		ResultSet result = null;
		try {
			pst = session.getConnection().prepareStatement(sql);
			result = pst.executeQuery();
			ResultSetMetaData md = result.getMetaData(); //获得结果集结构信息,元数据
			int columnCount = md.getColumnCount();   //获得列数
			while (result.next()) {
				Map<String,Object> rowData = new HashMap<String,Object>();
				for (int i = 1; i <= columnCount; i++) {
					rowData.put(md.getColumnName(i), result.getObject(i));
				}
				list.add(rowData);
			}
		} catch (SQLException e) {
			e.printStackTrace();
		}finally {
			if(pst!=null){
				try {
					pst.close();
				} catch (SQLException e) {
					e.printStackTrace();
				}
			}
			closeSqlSession(session);
		}
		return list;
	}
	
	/**
	 * 获取sqlSession
	 * @return
	 */
	public SqlSession getSqlSession(){
		return SqlSessionUtils.getSqlSession(sqlSessionTemplate.getSqlSessionFactory(),
				sqlSessionTemplate.getExecutorType(), sqlSessionTemplate.getPersistenceExceptionTranslator());
	}
	
	/**
	 * 关闭sqlSession
	 * @param session
	 */
	public void closeSqlSession(SqlSession session){
		SqlSessionUtils.closeSqlSession(session, sqlSessionTemplate.getSqlSessionFactory());
	}
	

	/**
	 * 获取小表下拉列表的字段
	 * @param sql
	 * @return
	 */
	public List<KeyValuePair> getDropDownList(String sql) {
		
		Pattern reg=Pattern.compile("select\\s+.*?\\s+from\\s+",Pattern.CASE_INSENSITIVE);
		Matcher fieldMatcher=reg.matcher(sql);
		if(fieldMatcher.find()) {
			 String fieldstring=fieldMatcher.group();
			 fieldstring=fieldstring.replace("select", "").replace("from", "").trim();
			 String[] fields=StringUtils.split(fieldstring, ',');
			// System.out.println("sql fields="+Arrays.toString(fields));
			 
			 List<Map<String, Object>> resultList=this.excuteQuerySql(sql);
			 if(resultList!=null && fields.length >=2) {
				 List<KeyValuePair> list=new ArrayList<KeyValuePair>();
				 for(Map<String, Object>item : resultList) {
					 KeyValuePair keyPair=new KeyValuePair();
					 keyPair.setKey(item.get(fields[1]).toString());
					 keyPair.setVal(item.get(fields[0]));
					 if(fields.length==3) keyPair.setPid((Long)item.get(fields[2]));
					 list.add(keyPair);
					 
				 }
				 return list; 
			 }
			 
		}
		
		return  null;


	
	}

}
