package com.TaskManageMentTool_DB.Security;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import com.TaskManageMentTool_DB.ENUM.Permission;
import com.TaskManageMentTool_DB.ENUM.Role;

public class RoleBasedPermission {
	
	public static Map<Role,Set<Permission>>getRoleBasedPermissions(){
		Map<Role,Set<Permission>>map= new HashMap<>();
		
		map.put(Role.ADMIN, new HashSet<>(Arrays.asList(Permission.ISSUE_VIEW,
				                                         Permission.ISSUE_EDIT,
				                                         Permission.ISSUE_CREATE,
				                                         Permission.ISSUE_DELETE,
				                                         Permission.COMMENT_ADD,
				                                         Permission.COMMENT_DELETE,
				                                         Permission.USER_MANAGE)));
		
		map.put(Role.MANAGER, new HashSet<>(Arrays.asList(Permission.ISSUE_VIEW,
				                                          Permission.ISSUE_EDIT,
				                                          Permission.ISSUE_CREATE,
				                                          Permission.COMMENT_ADD)));
		
		map.put(Role.DEVELOPER,  new HashSet<>(Arrays.asList(Permission.ISSUE_VIEW,
				                                              Permission.ISSUE_EDIT,
				                                              Permission.COMMENT_ADD)));
		map.put(Role.TESTER, new HashSet<>(Arrays.asList(Permission.ISSUE_VIEW,
			
				                                          Permission.COMMENT_ADD )));
		
		return map;
		
	}
}