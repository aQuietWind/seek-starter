package seek.starter.starter.web.argument.check.web.starter.config;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.context.properties.ConfigurationProperties;
import seek.starter.starter.support.config.object.web.argument.check.*;
import seek.starter.starter.web.argument.check.web.starter.enums.PackageEnum;
import seek.starter.starter.web.argument.check.web.starter.support.MultiPartFileCheckRule;

import java.time.LocalDateTime;


@ConfigurationProperties(PackageEnum.Full_Package_Prefix +"config")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PropertiesConfig {
    private long idCapacity=10000000000L;
    private StringCheckRule phone=new StringCheckRule("\\d{11}",false,false,false);
    private StringCheckRule name=new StringCheckRule(false,false,true,15,0);
    private StringCheckRule bigName=new StringCheckRule(false,false,true,40,0);
    private StringCheckRule title=new StringCheckRule(false,false,true,30,0);
    private StringCheckRule littleText=new StringCheckRule(false,false,true,200,0);
    private StringCheckRule shortText=new StringCheckRule(false,false,true,5000,0);
    private StringCheckRule normalText=new StringCheckRule(false,false,true,1000,0);
    private StringCheckRule mediumText=new StringCheckRule(false,false,true,2000,0);
    private StringCheckRule bigText=new StringCheckRule(false,false,true,5000,0);
    private StringCheckRule soBigText=new StringCheckRule(false,false,true,8000,0);
    private StringCheckRule introduce=new StringCheckRule(true,true,true,100,0);
    private StringCheckRule signature=new StringCheckRule(true,true,true,600,0);
    private StringCheckRule description=new StringCheckRule(true,true,true,500,0);
    private StringCheckRule realAddress=new StringCheckRule(true,true,true,50,0);
    private StringCheckRule password=new StringCheckRule(false,false,false,20,0);
    private StringCheckRule otp =new StringCheckRule("\\d{6}",false,false,false);
    private LongCheckRule commonId=new LongCheckRule(false,100*idCapacity,0);
    private LongCheckRule start=new LongCheckRule(false,Long.MAX_VALUE,0);
    private IntegerCheckRule sex=new IntegerCheckRule(true,1,0);
    private IntegerCheckRule need=new IntegerCheckRule(false,20,10);
    private DoubleCheckRule cost=new DoubleCheckRule(false,10000,0,2);
    private DoubleCheckRule soccer=new DoubleCheckRule(false,10,0,2);
    private CheckRule<LocalDateTime> startTime= arg -> arg != null && !arg.isBefore(LocalDateTime.now());
    private CheckRule<LocalDateTime> endTime= arg -> arg != null && !arg.isAfter(LocalDateTime.now());
    //3mb的数值,1mb是1048576
    private MultiPartFileCheckRule image=new MultiPartFileCheckRule(3145728,".img",".png",".jpg");

}
