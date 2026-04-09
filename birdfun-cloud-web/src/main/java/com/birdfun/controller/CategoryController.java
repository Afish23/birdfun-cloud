package com.birdfun.controller;

import com.birdfun.api.consumer.CategoryClient;
import com.birdfun.entity.vo.ResponseVO;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;


/**
 * @author Afish
 * @date 2025/3/23 10:11
 */
@RestController
@RequestMapping("/category")
public class CategoryController extends ABaseController{
    @Resource
    private CategoryClient categoryClient;

    @RequestMapping("/loadAllCategory")
    public ResponseVO loadAllCategory(){

       return getSuccessResponseVO(categoryClient.loadAllCategory());
    }
}
