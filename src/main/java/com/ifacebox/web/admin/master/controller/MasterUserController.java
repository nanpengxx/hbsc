package com.ifacebox.web.admin.master.controller;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.ObjectUtil;
import com.ifacebox.web.admin.controller.BaseBodyController;
import com.ifacebox.web.admin.master.dao.MasterUserGroupDao;
import com.ifacebox.web.admin.master.model.*;
import com.ifacebox.web.admin.master.service.MasterUserService;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.BaseResponse;
import com.ifacebox.web.common.model.ModelResponse;
import com.ifacebox.web.common.model.StatusResponse;
import com.ifacebox.web.common.model.UserAgent;
import com.ifacebox.web.modules.finance.model.FinanceRechargeInfo;
import com.ifacebox.web.modules.finance.service.FinanceRechargeInfoService;
import org.springframework.stereotype.Controller;
import org.springframework.util.ObjectUtils;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 *
 */
@Controller
public class MasterUserController extends BaseBodyController {

    @Resource
    private MasterUserGroupDao masterUserGroupDao;

    @Resource
    private FinanceRechargeInfoService financeRechargeInfoService;

    @PostMapping("/admin/login.json")
    @ResponseBody
    public ModelResponse<MasterUser> login(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MasterUserLogin masterUserLogin) {
        if (!masterUserService.isCaptcha(userAgent.getSession(), masterUserLogin.getCaptcha())) {
            return new ModelResponse<>(StatusResponse.LOGOUT, "验证码输入不正确！");
        }
        masterUserLogin.setPassword(permissionManager.hasPassword(masterUserLogin.getPassword()));
        MasterUser masterUser = masterUserService.login(masterUserLogin, userAgent);
        if (ObjectUtils.isEmpty(masterUser)) {
            return new ModelResponse<>(StatusResponse.LOGOUT, "登陆失败，请检查用户名密码是否正确！");
        }
        if (!MasterUserStatus.ENABLE.getStatusId().equals(masterUser.getStatusId())) {
            return new ModelResponse<>(StatusResponse.LOGOUT, "账号未启用，请联系管理员！");
        }
        traceLoggerService.addTraceLogger(userAgent, "用户登陆成功！【{}】", masterUser.toString());
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUser);
    }

    @GetMapping("/admin/user/attr.json")
    @ResponseBody
    public ModelResponse<List<Map<String, Object>>> attr(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, MasterUserAttr.toArray(userAgent.getMasterUser()));
    }

    @GetMapping("/admin/user/status.json")
    @ResponseBody
    public ModelResponse<List<Map<String, Object>>> status(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, MasterUserStatus.toArray(userAgent.getMasterUser()));
    }

    @GetMapping("/admin/user/type.json")
    @ResponseBody
    public ModelResponse<List<Map<String, Object>>> type(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, MasterUserTypeEnum.toUserTypeArray(userAgent.getMasterUser()));
    }
    @GetMapping("/admin/user/userType.json")
    @ResponseBody
    public ModelResponse<List<Map<String, Object>>> userType(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, MasterUserTypeEnum.toArray(userAgent.getMasterUser()));
    }
    @GetMapping("/admin/user/sysType.json")
    @ResponseBody
    public ModelResponse<List<Map<String, Object>>> sysType(@UserAgentRequest UserAgent userAgent) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, MasterUserTypeEnum.sysTypetoArray(userAgent.getMasterUser()));
    }

    @GetMapping("/admin/user/verify.json")
    @ResponseBody
    public ModelResponse<List<Map<String, Object>>> attr() {
        return new ModelResponse<>(StatusResponse.SUCCESS, MasterVerifyTypeEnum.toArray());
    }

    @GetMapping("/admin/user/logout.json")
    @ResponseBody
    public ModelResponse<List<Map<String, Object>>> logout(@UserAgentRequest UserAgent userAgent) {
        HttpSession session = userAgent.getSession();
        session.removeAttribute(MasterUserService.ADMIN_SESSION);
        return new ModelResponse<>(StatusResponse.SUCCESS, MasterVerifyTypeEnum.toArray());
    }

    @GetMapping("/admin/user/list.json")
    @ResponseBody
    public ModelResponse<List<MasterUser>> list(@UserAgentRequest UserAgent userAgent, MasterUserQuery userQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUserService.total(userQuery, userAgent.getMasterUser()), masterUserService.query(userQuery, userAgent.getMasterUser()));
    }

    @GetMapping("/admin/user/sys_list.json")
    @ResponseBody
    public ModelResponse<List<MasterUser>> sysList(@UserAgentRequest UserAgent userAgent, MasterUserQuery userQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUserService.sysTotal(userQuery, userAgent.getMasterUser()), masterUserService.sysQuery(userQuery, userAgent.getMasterUser()));
    }

    @GetMapping("/admin/user/all/sys_list.json")
    @ResponseBody
    public ModelResponse<List<MasterUser>> allSysList(@UserAgentRequest UserAgent userAgent, MasterUserQuery userQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUserService.allSysTotal(userQuery), masterUserService.allSysQuery(userQuery));
    }

    @GetMapping("/admin/user/mediaList.json")
    @ResponseBody
    public ModelResponse<List<MasterUser>> mediaList(@UserAgentRequest UserAgent userAgent, MasterUserQuery userQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        userQuery.setType(MasterUserTypeEnum.TYPE_MEDIA.getType().toString());
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUserService.sysTotal(userQuery, userAgent.getMasterUser()), masterUserService.sysQuery(userQuery, userAgent.getMasterUser()));
    }

    @GetMapping("/admin/user/rateList.json")
    @ResponseBody
    public ModelResponse<List<MasterUser>> rateList(@UserAgentRequest UserAgent userAgent, MasterUserQuery userQuery) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUserService.rateTotal(userQuery, userAgent.getMasterUser()), masterUserService.queryRate(userQuery, userAgent.getMasterUser()));
    }

    @GetMapping("/admin/user/queryByUserName.json")
    @ResponseBody
    public ModelResponse<MasterUser> list(@UserAgentRequest UserAgent userAgent, String username) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new ModelResponse<>(StatusResponse.LOGOUT);
        }
        return new ModelResponse<>(StatusResponse.SUCCESS, masterUserService.queryByUsername(username));
    }

    @PostMapping("/admin/user/save.json")
    @ResponseBody
    public BaseResponse save(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MasterUser masterUser) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (!ObjectUtils.isEmpty(masterUserService.queryByUsername(masterUser.getUsername()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户名称已存在！");
        }
        if (!ObjectUtils.isEmpty(masterUserService.queryByMobile(masterUser.getMobile()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户手机号码已存在！");
        }
        if (!ObjectUtils.isEmpty(masterUserService.queryByEmail(masterUser.getEmail()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户邮箱地址已存在！");
        }
        //非管理员
        if (!userAgent.getMasterUser().getUsername().equals(MasterUserService.ADMIN_NAME)
                || userAgent.getMasterUser().getAttrId().intValue() != MasterUserAttr.ADMIN.getAttrId().intValue()) {

            if (userAgent.getMasterUser().getType().intValue() == masterUser.getType().intValue()) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "不可创建该类型用户");
            }
        }
        if (masterUser.getGroupId().length <= 0) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "分组不可为空!");
        }
        //默认密码为手机号码的后6位
        masterUser.setPassword(permissionManager.hasPassword(masterUser.getMobile().substring(masterUser.getMobile().length() - 6)));
        if (masterUserService.save(masterUser, userAgent)) {
            traceLoggerService.addTraceLogger(userAgent, "添加用户成功！【{}】", masterUser.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.SAVE_FAIL);
        }
    }

    @PutMapping("/admin/user/edit.json")
    @ResponseBody
    public BaseResponse edit(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MasterUser masterUser) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterUser oldMasterUser = masterUserService.queryById(masterUser.getId());
        if (ObjectUtils.isEmpty(oldMasterUser)) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "修改的用户不存在！");
        }
        if (MasterUserService.ADMIN_NAME.equals(oldMasterUser.getUsername())) {
            if (masterUser.getAttrId().intValue() != MasterUserAttr.ADMIN.getAttrId().intValue()) {
                return new BaseResponse(StatusResponse.SAVE_FAIL, "超级管理员属性只能是管理员");
            }
        }
        if (MasterUserService.ADMIN_NAME.equals(oldMasterUser.getUsername())
                && !MasterUserService.ADMIN_NAME.equals(userAgent.getMasterUser().getUsername())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "你不能修改超级管理员的信息！");
        }
        if (!oldMasterUser.getUsername().equals(masterUser.getUsername())) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户名称不能修改！");
        }
        if (!oldMasterUser.getMobile().equals(masterUser.getMobile())
                && !ObjectUtils.isEmpty(masterUserService.queryByMobile(masterUser.getMobile()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户手机号码已存在！");
        }
        if (!oldMasterUser.getEmail().equals(masterUser.getEmail())
                && !ObjectUtils.isEmpty(masterUserService.queryByEmail(masterUser.getEmail()))) {
            return new BaseResponse(StatusResponse.SAVE_FAIL, "用户邮箱地址已存在！");
        }
        List<MasterUserGroup> userGroupList = masterUserGroupDao.queryByUserId(masterUser.getId());
        List<Integer> groupId = new ArrayList<>();
        for (MasterUserGroup userGroup : userGroupList) {
            groupId.add(userGroup.getGroupId());
        }
        oldMasterUser.setGroupId(groupId.toArray(new Integer[0]));

        //本账户编辑信息时
//        if (userAgent.getMasterUser().getId().equals(masterUser.getId())
//                && !(userAgent.getMasterUser().getUsername().equals(MasterUserService.ADMIN_NAME))) {
//            if (!oldMasterUser.getType().equals(masterUser.getType())) {
//                return new BaseResponse(StatusResponse.SAVE_FAIL, "不可更改自己用户类型");
//            }
//            if (!ArrayUtil.equals(oldMasterUser.getGroupId(), masterUser.getGroupId())) {
//                return new BaseResponse(StatusResponse.SAVE_FAIL, "不可自行更改用户分组");
//            }
//            if (oldMasterUser.getAttrId().intValue() != masterUser.getAttrId().intValue()) {
//                return new BaseResponse(StatusResponse.SAVE_FAIL, "不可更改自己账户状态!");
//            }
//        }

        if(userAgent.getMasterUser().getId().equals(masterUser.getId())){
            return new BaseResponse(StatusResponse.SAVE_FAIL, "不可编辑自己账户！");
        }
        //非管理员
        if (!userAgent.getMasterUser().getUsername().equals(MasterUserService.ADMIN_NAME)
                || userAgent.getMasterUser().getAttrId().intValue() != MasterUserAttr.ADMIN.getAttrId().intValue()) {
            if (userAgent.getMasterUser().getId().intValue() != masterUser.getId().intValue()) {
                if (userAgent.getMasterUser().getType().intValue() == masterUser.getType().intValue()) {
                    return new BaseResponse(StatusResponse.SAVE_FAIL, "不可编辑成该类型用户");
                }
            }
        }

        if (masterUserService.edit(masterUser, userAgent)) {
            traceLoggerService.addTraceLogger(userAgent, "修改用户成功！【{}】", masterUser.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @PutMapping("/admin/user/updateRate.json")
    @ResponseBody
    public BaseResponse updateRate(@UserAgentRequest UserAgent userAgent, @RequestBody MasterUser masterUser) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        //非销售管理员和销售无权进行修改
        if (userAgent.getMasterUser().getType().intValue() == MasterUserTypeEnum.TYPE_SELL_CHIEF.getType().intValue()
                || userAgent.getMasterUser().getType().intValue() == MasterUserTypeEnum.TYPE_SELL_COMMON.getType().intValue()) {
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "没有修改系数权限!");
        }
        //用户不是销售管理员或销售;提成系数设置成默认的0
        String defaultRate = "0";
        MasterUser oldMasterUser = masterUserService.queryById(masterUser.getId());
        if (ObjectUtils.isEmpty(oldMasterUser)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "修改的用户不存在！");
        }
        if (userAgent.getMasterUser().getId().intValue() == masterUser.getId().intValue()) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "不可修改自己系数!");
        }
        //系数小于0或者大于1，则提示
        if (NumberUtil.compare(Double.parseDouble(masterUser.getCommissionRate()), 0) < 0
                || (NumberUtil.compare(Double.parseDouble(masterUser.getCommissionRate()), 1) > 0)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "提成系数有效范围为(0-1)");
        }
        //编辑系数,会把系数设置成未通过
        masterUser.setVerifyId(MasterVerifyTypeEnum.VERIFY_DEFAULT.getType());
        if (masterUserService.updateRate(masterUser)) {
            traceLoggerService.addTraceLogger(userAgent, "修改用户系数成功！【{}】", masterUser.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @PutMapping("/admin/user/verifyRate.json")
    @ResponseBody
    public BaseResponse verifyRate(@UserAgentRequest UserAgent userAgent, @RequestBody MasterUser masterUser) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (userAgent.getMasterUser().getType().intValue() != MasterUserTypeEnum.TYPE_SELL_CHIEF.getType()) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "没有审核系数权限!");
        }
        //用户不是销售管理员或销售;提成系数设置成默认的0
        String defaultRate = "0";
        MasterUser oldMasterUser = masterUserService.queryById(masterUser.getId());
        if (ObjectUtils.isEmpty(oldMasterUser)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "修改的用户不存在！");
        }
        if (userAgent.getMasterUser().getId().intValue() == masterUser.getId().intValue()) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "不可审核自己状态!");
        }
        if (oldMasterUser.getType().intValue() != MasterUserTypeEnum.TYPE_SELL_COMMON.getType()
                || oldMasterUser.getType().intValue() == MasterUserTypeEnum.TYPE_SELL_AGENT.getType().intValue()) {
            masterUser.setCommissionRate(defaultRate);
        }
        if (masterUserService.updateVerify(masterUser)) {
            traceLoggerService.addTraceLogger(userAgent, "修改用户系数成功！【{}】", masterUser.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.UPDATE_FAIL);
        }
    }

    @DeleteMapping("/admin/user/delete.json")
    @ResponseBody
    public BaseResponse delete(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterUser masterUser = masterUserService.queryById(id);
        Long createMasterUser = masterUserService.countByUsername(masterUser.getUsername());
        if (ObjectUtils.isEmpty(masterUser)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "删除的用户不存在！");
        }
        if (MasterUserService.ADMIN_NAME.equals(masterUser.getUsername())) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "超级管理员不能删除！");
        }
        if (masterUser.getId().equals(userAgent.getMasterUser().getId())) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "自己不能删除自己！");
        }
        if (masterUser.getStatusId().intValue() == MasterUserStatus.ENABLE.getStatusId().intValue()) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "启用状态下用户不可被删除！");
        }
        //易投用户不需要判断
        if(masterUser.getType().intValue()!=MasterUserTypeEnum.TYPE_YITOU.getType().intValue()){
            if (createMasterUser>=1) {
                return new BaseResponse(StatusResponse.DELETE_FAIL, "该用户下有子用户,请先删除该用户下的子用户！");
            }
        }
        //是否有余额
        FinanceRechargeInfo financeRechargeInfo = financeRechargeInfoService.queryInfoByUserId(id+"");
        if(financeRechargeInfo!=null&&(NumberUtil.toBigDecimal(financeRechargeInfo.getFrozenAmount()).compareTo(NumberUtil.toBigDecimal("0"))>0
                ||NumberUtil.toBigDecimal(financeRechargeInfo.getTotalBalance()).compareTo(NumberUtil.toBigDecimal("0"))>0)){
            return new BaseResponse(StatusResponse.DELETE_FAIL,"用户余额未提现！不可删除！");
        }


        //有佣金
        if(financeRechargeInfo!=null&&(financeRechargeInfo.getTotalIncome()!=null
                &&NumberUtil.toBigDecimal(financeRechargeInfo.getTotalIncome()).compareTo(NumberUtil.toBigDecimal("0"))>0)){
            return new BaseResponse(StatusResponse.DELETE_FAIL,"用户佣金未提现！不可删除！");
        }
        if (masterUserService.delete(id,masterUser.getUsername())) {
            traceLoggerService.addTraceLogger(userAgent, "删除用户成功！【{}】", masterUser.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @GetMapping("/admin/user/reset.json")
    @ResponseBody
    public BaseResponse reset(@UserAgentRequest UserAgent userAgent, @RequestParam Integer id) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterUser masterUser = masterUserService.queryById(id);
        if (ObjectUtils.isEmpty(masterUser)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "重置密码的用户不存在！");
        }
        if (MasterUserService.ADMIN_NAME.equals(masterUser.getUsername())) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "超级管理员的密码不能重置！");
        }
        if (masterUser.getId().equals(userAgent.getMasterUser().getId())) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "自己不能重置自己的密码！");
        }
        //默认密码为手机号码的后6位
        masterUser.setPassword(permissionManager.hasPassword(masterUser.getMobile().substring(masterUser.getMobile().length() - 6)));
        if (masterUserService.editPassword(masterUser)) {
            traceLoggerService.addTraceLogger(userAgent, "重置用户密码成功！【{}】", masterUser.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }

    @GetMapping("/admin/user/unlock.json")
    @ResponseBody
    public BaseResponse unlock(@UserAgentRequest UserAgent userAgent, String lockPassword) {
        if (!permissionManager.hasLogin(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        if (!userAgent.getMasterUser().getPassword().equals(permissionManager.hasPassword(lockPassword))) {
            return new BaseResponse(StatusResponse.VALID_FAIL, "密码输入错误，解锁失败！");
        }
        return new BaseResponse(StatusResponse.SUCCESS);
    }

    @PostMapping("/admin/user/password.json")
    @ResponseBody
    public BaseResponse password(@UserAgentRequest UserAgent userAgent, @RequestBody @Validated MasterUserPassword userPassword) {
        if (!permissionManager.hasPermission(userAgent)) {
            return new BaseResponse(StatusResponse.LOGOUT);
        }
        MasterUser masterUser = masterUserService.queryById(userAgent.getMasterUser().getId());
        if (ObjectUtils.isEmpty(masterUser)) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "用户不存在！");
        }
        if (!masterUser.getPassword().equals(permissionManager.hasPassword(userPassword.getOldPassword()))) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "原密码输入不正确！");
        }
        if (!userPassword.getPassword().equals(userPassword.getConfirmPassword())) {
            return new BaseResponse(StatusResponse.DELETE_FAIL, "新密码输入不一致！");
        }
        masterUser.setPassword(permissionManager.hasPassword(userPassword.getPassword()));
        if (masterUserService.editPassword(masterUser)) {
            traceLoggerService.addTraceLogger(userAgent, "用户修改密码成功！【{}】", masterUser.toString());
            return new BaseResponse(StatusResponse.SUCCESS);
        } else {
            return new BaseResponse(StatusResponse.DELETE_FAIL);
        }
    }
}