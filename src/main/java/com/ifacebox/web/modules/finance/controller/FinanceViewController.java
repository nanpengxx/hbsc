package com.ifacebox.web.modules.finance.controller;

import com.ifacebox.web.admin.controller.BaseViewController;
import com.ifacebox.web.admin.master.model.MasterUserTypeEnum;
import com.ifacebox.web.common.annotation.UserAgentRequest;
import com.ifacebox.web.common.model.UserAgent;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
public class FinanceViewController extends BaseViewController {

    /**
     * 财务列表
     * @param userAgent
     * @return
     */
    @GetMapping("/views/finance/finance_list.html")
    public ModelAndView finance(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_list.html");
        return modelAndView;
    }

    /**
     * 财务信息
     * @param userAgent
     * @return
     */
    @GetMapping("/views/finance/finance_info.html")
    public ModelAndView financeInfo(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_info.html");
        return modelAndView;
    }

    /**
     * 发票信息
     * @param userAgent
     * @return
     */
    @GetMapping("/views/finance/finance_bill_info.html")
    public ModelAndView financeBillInfo(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_bill_info.html");
        return modelAndView;
    }
    @GetMapping("/views/finance/finance_bill_list.html")
    public ModelAndView financeBillList(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_bill_list.html");
        return modelAndView;
    }

    /**
     * 账户余额
     * @param userAgent
     * @return
     */
    @GetMapping("/views/finance/finance_balance_info.html")
    public ModelAndView financeBalance(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("userType",userAgent.getMasterUser().getType());
        modelAndView.setViewName("views/admin/finance/finance_balance_info.html");
        return modelAndView;
    }
    @GetMapping("/views/finance/recharge_list.html")
    public ModelAndView recharge(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("userType",Integer.toString(userAgent.getMasterUser().getType()));
        modelAndView.setViewName("views/admin/finance/recharge_list.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/recharge_detail_list.html")
    public ModelAndView rechargeDetail(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/recharge_detail_list.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/refund_list.html")
    public ModelAndView refund(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/refund_list.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/finance_count.html")
    public ModelAndView financeCount(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_count.html");
        return modelAndView;
    }
    @GetMapping("/views/finance/finance_consume_count.html")
    public ModelAndView financeConsumeCount(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_consume_count.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/finance_apply.html")
    public ModelAndView financeApply(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_apply.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/finance_examine.html")
    public ModelAndView financeExamine(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("financeType", MasterUserTypeEnum.TYPE_FINANCE.getType().equals(userAgent.getMasterUser().getType())?1:0);
        modelAndView.setViewName("views/admin/finance/finance_examine.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/finance_withdrawal.html")
    public ModelAndView financeWithdrawal(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_withdrawal.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/finance_withdrawal_verify.html")
    public ModelAndView financeWithdrawalVerify(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("userType",userAgent.getMasterUser().getType());
        modelAndView.setViewName("views/admin/finance/finance_withdrawal_verify.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/finance_bonus_count.html")
    public ModelAndView financeBonusCount(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_bonus_count.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/finance_apply_bill.html")
    public ModelAndView finnaceApplyBill(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_apply_bill.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/finance_apply_bill_record.html")
    public ModelAndView financeBillRecord(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_apply_bill_record.html");
        return modelAndView;
    }
    @GetMapping("/views/finance/recharge_detail_iframe.html")
    public ModelAndView rechargeDetailIframe(@UserAgentRequest UserAgent userAgent,String billId) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.getModelMap().addAttribute("billId",billId);
        modelAndView.setViewName("views/admin/finance/recharge_detail_iframe.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/finance_company_count.html")
    public ModelAndView financeCompanyCount(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_company_count.html");
        return modelAndView;
    }

    @GetMapping("/views/finance/finance_set_list.html")
    public ModelAndView financeTimeSet(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.setViewName("views/admin/finance/finance_set_list.html");
        return modelAndView;
    }

    /**
     * 透支设置
     * @param userAgent
     * @return
     */
    @GetMapping("/views/finance/finance_overdraw_list.html")
    public ModelAndView financeOverdrawList(@UserAgentRequest UserAgent userAgent) {
        ModelAndView modelAndView = new ModelAndView();
        if (!permissionManager.hasPermission(userAgent)) {
            modelAndView.setViewName(VIEWS_ADMIN_LOGOUT);
            return modelAndView;
        }
        modelAndView.addObject("userType",Integer.toString(userAgent.getMasterUser().getType()));
        modelAndView.setViewName("views/admin/finance/recharge_overdraw_list.html");
        return modelAndView;
    }


}
