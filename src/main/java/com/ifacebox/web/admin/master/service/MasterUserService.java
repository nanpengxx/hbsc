package com.ifacebox.web.admin.master.service;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.ifacebox.web.admin.im.dao.ChatUserDao;
import com.ifacebox.web.admin.im.model.ChatUser;
import com.ifacebox.web.admin.im.model.ChatUserStatus;
import com.ifacebox.web.admin.im.service.ChatUserService;
import com.ifacebox.web.admin.master.dao.MasterDelDao;
import com.ifacebox.web.admin.master.dao.MasterUserAgentBindDao;
import com.ifacebox.web.admin.master.dao.MasterUserDao;
import com.ifacebox.web.admin.master.dao.MasterUserGroupDao;
import com.ifacebox.web.admin.master.model.*;
import com.ifacebox.web.common.model.UserAgent;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;
import org.springframework.util.StringUtils;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

/**
 * @author znn
 */
@Service
public class MasterUserService {
    public static final String ADMIN_NAME = "admin";
    public static final String ADMIN_SESSION = "admin_session";
    public static final String ADMIN_CAPTCHA_SESSION = "admin_captcha_session";
    @Resource
    private MasterUserDao masterUserDao;
    @Resource
    private MasterUserGroupDao masterUserGroupDao;
    @Resource
    private ChatUserDao chatUserDao;
    @Resource
    private MasterDelDao masterDelDao;
    @Resource
    private MasterUserAgentBindDao masterUserAgentBindDao;

    public List<MasterUser> queryByAll() {
        return masterUserDao.queryByAll();
    }

    public List<MasterUser> query(MasterUserQuery masterUserQuery, MasterUser masterUser1) {
        String ids=queryAllUserId(masterUser1);
        String bindIds=queryBindUserId(masterUser1);
        List<MasterUser> userList = masterUserDao.query(masterUserQuery, masterUser1,ids+bindIds);
        return getMasterUsers(userList);
    }

    public List<MasterUser> sysQuery(MasterUserQuery masterUserQuery, MasterUser masterUser1) {
        String ids=queryAllUserId(masterUser1);
        List<MasterUser> userList = masterUserDao.sysQuery(masterUserQuery, masterUser1,ids);
        return getMasterUsers(userList);
    }




    public List<MasterUser> queryRate(MasterUserQuery masterUserQuery, MasterUser masterUser1) {
        String ids=queryAllUserId(masterUser1);
        String bindIds=queryBindUserId(masterUser1);
        List<MasterUser> userList = masterUserDao.queryRate(masterUserQuery, masterUser1,ids+bindIds);
        return getMasterUsers(userList);
    }

    /**
     * 查询所有用户，封住ID
     * 封装后的格如下:1,2,3
     * @param masterUser1
     * @return
     */
    public String queryAllUserId(MasterUser masterUser1) {
        //账户类型为销售代|销售管理员|或销售遍历该用户下所有userID
        StringBuilder sb = new StringBuilder();
        if(masterUser1.getType().equals(MasterUserTypeEnum.TYPE_SELL_AGENT.getType())
                ||masterUser1.getType().equals(MasterUserTypeEnum.TYPE_SELL_COMMON.getType())
                ||masterUser1.getType().equals(MasterUserTypeEnum.TYPE_SELL_CHIEF.getType())
                ||masterUser1.getType().equals(MasterUserTypeEnum.TYPE_SALES.getType())
                ||masterUser1.getType().equals(MasterUserTypeEnum.TYPE_SALES_VP.getType())){
            getAllChildUser(sb,masterUser1);
        }
        return sb.toString();
    }

    public String queryBindUserId(MasterUser masterUser){
        StringBuilder sb = new StringBuilder();
        List<MasterUser> users=masterUserAgentBindDao.queryByBindUserId(StrUtil.toString(masterUser.getId()));
        if(ObjectUtil.isNotEmpty(users)){
            for(MasterUser masterUser1:users){
                sb.append(StrUtil.toString(masterUser1.getId()));
                sb.append(",");
                getAllChildUser(sb,masterUser1);
            }
        }
        return sb.toString();
    }

    /**
     *遍历获取用户及用户下所有userID
     * @param sb
     * @param masterUser
     * @return
     */
    public String getAllChildUser(StringBuilder sb,MasterUser masterUser){
        //根据用户名称查找其创建的用户
        List<MasterUser> firstMasterUsers = masterUserDao.queryByCreateUserName(masterUser.getUsername());
        if(ObjectUtil.isNotEmpty(firstMasterUsers)){
            for (MasterUser firstMasterUser : firstMasterUsers) {
                sb.append(firstMasterUser.getId());
                sb.append(",");
                //遍历获取userID
                getAllChildUser(sb,firstMasterUser);
            }
        }
        return sb.toString();
    }


    private List<MasterUser> getMasterUsers(List<MasterUser> userList) {
        for (MasterUser masterUser : userList) {
            masterUser.setAttrExplain(this.getAttrExplain(masterUser.getAttrId()));
            masterUser.setStatusExplain(this.getStatusExplain(masterUser.getStatusId()));
            masterUser.setTypeExplain(this.getTypeExplain(masterUser.getType()));
            masterUser.setVerifyExplain(this.getVerifyExplain(masterUser.getVerifyId()));
            List<MasterUserGroup> userGroupList = masterUserGroupDao.queryByUserId(masterUser.getId());
            List<Integer> groupId = new ArrayList<>();
            for (MasterUserGroup userGroup : userGroupList) {
                groupId.add(userGroup.getGroupId());
            }
            masterUser.setGroupId(groupId.toArray(new Integer[0]));
        }
        return userList;
    }

    public Long total(MasterUserQuery masterUserQuery, MasterUser masterUser) {
        String ids=queryAllUserId(masterUser);
        String bindIds=queryBindUserId(masterUser);
        return masterUserDao.total(masterUserQuery, masterUser,ids+bindIds);
    }
    public Long sysTotal(MasterUserQuery masterUserQuery, MasterUser masterUser) {
        String ids=queryAllUserId(masterUser);
        return masterUserDao.sysTotal(masterUserQuery, masterUser,ids);
    }

    public Long allSysTotal(MasterUserQuery masterUserQuery) {
        return masterUserDao.allSysTotal(masterUserQuery);
    }

    public List<MasterUser> allSysQuery(MasterUserQuery masterUserQuery) {
        return masterUserDao.allSysQuery(masterUserQuery);
    }

    public Long rateTotal(MasterUserQuery masterUserQuery, MasterUser masterUser) {
        String ids=queryAllUserId(masterUser);
        String bindIds=queryBindUserId(masterUser);
        return masterUserDao.totalRate(masterUserQuery, masterUser,ids+bindIds);
    }

    public MasterUser queryById(Integer id) {
        return masterUserDao.queryById(id);
    }

    public MasterUser queryCreateUserByName(String userName) {
        MasterUser user = masterUserDao.queryByUsername(userName);
        return masterUserDao.queryByUsername(user.getCreateUser());
    }

    public List<MasterUser> queryListByUsername(String userName) {
        return masterUserDao.queryListByUsername(userName);
    }


    public MasterUser queryByUsername(String username) {
        return masterUserDao.queryByUsername(username);
    }

    public Long countByUsername(String username) {
        return masterUserDao.countByUsername(username);
    }

    public MasterUser queryByMobile(String mobile) {
        return masterUserDao.queryByMobile(mobile);
    }

    public MasterUser queryByEmail(String email) {
        return masterUserDao.queryByEmail(email);
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean save(MasterUser masterUser, UserAgent userAgent) {
        masterUser.setCreateUser(userAgent.getMasterUser().getUsername());
        if (StringUtils.isEmpty(masterUser.getCommissionRate())) {
            masterUser.setCommissionRate("0");
        }
        if(StrUtil.isEmpty(masterUser.getDepartmentId())){
            masterUser.setDepartmentId("");
        }
        if (!ObjectUtils.isEmpty(masterUserDao.save(masterUser))) {
            this.saveUserGroup(masterUser);
            this.saveChatUser(masterUser);
            return true;
        }
        return false;
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean edit(MasterUser masterUser, UserAgent userAgent) {
        MasterUser oldMasterUser=masterUserDao.queryById(masterUser.getId());
        //如果部门进行修改，则需要所有部门进行修改;
        if(!StrUtil.equals(oldMasterUser.getDepartmentId(),masterUser.getDepartmentId())){
            String ids=queryAllUserId(masterUser);
            masterUserDao.updateDepartmentIdByUserIds(masterUser.getDepartmentId(),ids);
        }

        masterUser.setUpdateUser(userAgent.getMasterUser().getUsername());
        if (!ObjectUtils.isEmpty(masterUserDao.edit(masterUser))) {
            this.saveUserGroup(masterUser);
            this.saveChatUser(masterUser);
            return true;
        }
        return false;
    }

    public boolean updateRate(MasterUser masterUser) {
        return masterUserDao.updateRate(masterUser) > 0 ? true : false;
    }

    public boolean updateVerify(MasterUser masterUser) {
        return masterUserDao.updateVerify(masterUser) > 0 ? true : false;
    }

    private void saveUserGroup(MasterUser masterUser) {
        masterUserGroupDao.delete(masterUser.getId());
        for (Integer groupId : masterUser.getGroupId()) {
            MasterUserGroup userGroup = new MasterUserGroup();
            userGroup.setUserId(masterUser.getId());
            userGroup.setGroupId(groupId);
            masterUserGroupDao.save(userGroup);
        }
    }

    private void saveChatUser(MasterUser masterUser) {
        ChatUser chatUser = new ChatUser();
        chatUser.setId(masterUser.getId());
        chatUser.setUsername(masterUser.getUsername() + "（" + masterUser.getName() + "）");
        if (ObjectUtils.isEmpty(chatUserDao.queryById(masterUser.getId()))) {
            chatUser.setAvatar(ChatUserService.AVATAR);
            chatUser.setStatus(ChatUserStatus.online.name());
            chatUserDao.save(chatUser);
        } else {
            chatUserDao.edit(chatUser);
        }
    }

    public boolean editPassword(MasterUser masterUser) {
        return !ObjectUtils.isEmpty(masterUserDao.editPassword(masterUser));
    }

    @Transactional(rollbackFor = Exception.class)
    public boolean delete(Integer id,String userName) {
        if (!ObjectUtils.isEmpty(masterUserDao.delete(id))) {
            masterUserGroupDao.delete(id);
            chatUserDao.delete(id);
            //删除其他用户信息
            masterDelDao.deleteFinanceInfo(id);
            masterDelDao.deleteFinanceRechargeDetail(id);
            masterDelDao.deleteFinanceRechargeInfo(id);
            masterDelDao.deleteIndustryApply(id);
            masterDelDao.deleteMasterRecommend(userName);
            masterDelDao.deleteMaterial(id);
            masterDelDao.deleteOrderInfoList(userName);
            masterDelDao.deleteWeixinBind(id);
            masterDelDao.deleteCreateInfo(userName);
            masterDelDao.deleteWxBind(id);
            return true;
        }
        return false;
    }

    public MasterUser login(MasterUserLogin masterUserLogin, UserAgent userAgent) {
        MasterUser masterUser = masterUserDao.queryByUsernameAndPassword(masterUserLogin.getUsername(), masterUserLogin.getPassword());
        if (ObjectUtils.isEmpty(masterUser)) {
            masterUser = masterUserDao.queryByMobileAndPassword(masterUserLogin.getUsername(), masterUserLogin.getPassword());
        }
//        if (ObjectUtils.isEmpty(masterUser)) {
//            masterUser = masterUserDao.queryByEmailAndPassword(masterUserLogin.getUsername(), masterUserLogin.getPassword());
//        }
        if (!ObjectUtils.isEmpty(masterUser)) {
            userAgent.setMasterUser(masterUser);
            masterUser.setLoginIp(userAgent.getIp());
            masterUserDao.editLogin(masterUser);
        }
        return masterUser;
    }

    public MasterUser login(MasterUser masterUser, UserAgent userAgent) {
        if (!ObjectUtils.isEmpty(masterUser)) {
            userAgent.setMasterUser(masterUser);
            masterUser.setLoginIp(userAgent.getIp());
            masterUserDao.editLogin(masterUser);
        }
        return masterUser;
    }

    public void setCaptcha(HttpSession session, String captcha) {
        session.setAttribute(MasterUserService.ADMIN_CAPTCHA_SESSION, captcha);
    }

    public boolean isCaptcha(HttpSession session, String captcha) {
        Object oldCaptcha = session.getAttribute(MasterUserService.ADMIN_CAPTCHA_SESSION);
        if (!ObjectUtils.isEmpty(oldCaptcha) && ((String) oldCaptcha).equalsIgnoreCase(captcha)) {
            session.removeAttribute(MasterUserService.ADMIN_CAPTCHA_SESSION);
            return true;
        }
        return false;
    }

    private String getAttrExplain(Integer attrId) {
        for (MasterUserAttr menuBarAttr : MasterUserAttr.values()) {
            if (menuBarAttr.getAttrId().equals(attrId)) {
                return menuBarAttr.getAttrExplain();
            }
        }
        return MasterMenuAttr.UNKNOWN.getAttrExplain();
    }

    private String getStatusExplain(Integer statusId) {
        for (MasterUserStatus menuBarStatus : MasterUserStatus.values()) {
            if (menuBarStatus.getStatusId().equals(statusId)) {
                return menuBarStatus.getStatusExplain();
            }
        }
        return MasterMenuStatus.UNKNOWN.getStatusExplain();
    }

    public String getTypeExplain(Integer type) {
        for (MasterUserTypeEnum menuType : MasterUserTypeEnum.values()) {
            if (menuType.getType().equals(type)) {
                return menuType.getName();
            }
        }
        return "";
    }

    private String getVerifyExplain(Integer verifyId) {
        for (MasterVerifyTypeEnum verifyBarAttr : MasterVerifyTypeEnum.values()) {
            if (verifyBarAttr.getType().equals(verifyId)) {
                return verifyBarAttr.getName();
            }
        }
        return "";
    }

    public List<MasterUser> queryByType(MasterUser masterUser,MasterUserBindQuery masterUserBindQuery,String type){
        String ids=queryAllUserId(masterUser);
        return masterUserDao.queryByType(masterUser,masterUserBindQuery,type,ids);
    }

    public Long totalByType(MasterUser masterUser,MasterUserBindQuery masterUserBindQuery,String type){
        String ids=queryAllUserId(masterUser);
        return masterUserDao.totalByType(masterUser,masterUserBindQuery,type,ids);
    }
}
