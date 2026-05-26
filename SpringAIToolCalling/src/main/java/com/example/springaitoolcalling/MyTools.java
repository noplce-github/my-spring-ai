package com.example.springaitoolcalling;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;

/**
 * 工具类
 */

@Component
public class MyTools {

    Logger log= LoggerFactory.getLogger(MyTools.class);

    @Tool(name="getCurrentTime",description = "返回当前系统时间")
    public String getCurrentTime(){
        log.info("调用 getCurrentTime 工具。。。");
        return LocalDateTime.now().toString();
    }

    //
    @Tool(description = "对两个数字执行加(add)、减(subtract)、乘(multiply)、除(divide)运算")
    public double calculate(
            @ToolParam(description = "第一个数字") double a,
            @ToolParam(description = "第二个数字") double b,
            @ToolParam(description = "运算类型") String operation
    ){
        log.info("调用 calculate 工具，第一个参数："+a+",第二个参数:"+b+"第三个参数："+operation);
        double result =0;
        switch (operation){
            case "add":
                result = a+b;
                break;
            case "subtract":
                result = a-b;
                break;
            case "multiply":
                result = a*b;
                break;
            case "divide":
                if(b!=0){
                    result = a/b;
                }
                break;
            default:
                result=0;
        }

        return result;

    }


    private RestTemplate restTemplate = new RestTemplate();

    @Tool(description = "查询指定省份油价，直接返回完整JSON字符串")
    public String getOilPriceJson(@ToolParam(description = "省份名称") String province){
        log.info("调用 getOilPriceJson 工具,省份："+province);

        String url = String.format("http://shanhe.kim/api/youjia/youjia.php?province=%s", province);

        return restTemplate.getForObject(url,String.class);
    }





}
