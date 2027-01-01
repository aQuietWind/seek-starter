package seek.starter.starter.web.argument.check.web.starter.core;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Autowired;
import seek.starter.starter.support.config.object.web.argument.check.CheckRule;
import seek.starter.starter.support.argument.check.aop.starter.core.CheckEntry;
import seek.starter.starter.support.argument.check.aop.starter.core.CheckStore;
import seek.starter.starter.web.argument.check.web.starter.config.PropertiesConfig;
import seek.starter.starter.web.argument.check.web.starter.enums.ArgumentEnum;

public class Stuff {
    private final PropertiesConfig propertiesConfig;
    private final CheckStore checkStore;
    @Autowired
    public Stuff(PropertiesConfig propertiesConfig, CheckStore checkStore) {
        this.propertiesConfig = propertiesConfig;
        this.checkStore = checkStore;
    }
    @PostConstruct
    public void init(){
        checkStore.putIfAbsent(
                quickBuild(ArgumentEnum.Phone, propertiesConfig.getPhone()),
                quickBuild(ArgumentEnum.Name, propertiesConfig.getName()),
                quickBuild(ArgumentEnum.BigName, propertiesConfig.getBigName()),
                quickBuild(ArgumentEnum.Title, propertiesConfig.getTitle()),
                quickBuild(ArgumentEnum.LittleText, propertiesConfig.getLittleText()),
                quickBuild(ArgumentEnum.ShortText, propertiesConfig.getShortText()),
                quickBuild(ArgumentEnum.NormalText, propertiesConfig.getNormalText()),
                quickBuild(ArgumentEnum.MediumText, propertiesConfig.getMediumText()),
                quickBuild(ArgumentEnum.BigText, propertiesConfig.getBigText()),
                quickBuild(ArgumentEnum.SoBigText, propertiesConfig.getSoBigText()),
                quickBuild(ArgumentEnum.Introduce, propertiesConfig.getIntroduce()),
                quickBuild(ArgumentEnum.Signature, propertiesConfig.getSignature()),
                quickBuild(ArgumentEnum.Description, propertiesConfig.getDescription()),
                quickBuild(ArgumentEnum.RealAddress, propertiesConfig.getRealAddress()),
                quickBuild(ArgumentEnum.Password, propertiesConfig.getPassword()),
                quickBuild(ArgumentEnum.CommonId, propertiesConfig.getCommonId()),
                quickBuild(ArgumentEnum.Start, propertiesConfig.getStart()),
                quickBuild(ArgumentEnum.Need, propertiesConfig.getNeed()),
                quickBuild(ArgumentEnum.Sex, propertiesConfig.getSex()),
                quickBuild(ArgumentEnum.Otp, propertiesConfig.getOtp()),
                quickBuild(ArgumentEnum.Cost, propertiesConfig.getCost()),
                quickBuild(ArgumentEnum.Soccer, propertiesConfig.getSoccer()),
                quickBuild(ArgumentEnum.StartTime, propertiesConfig.getStartTime()),
                quickBuild(ArgumentEnum.EndTime, propertiesConfig.getEndTime()),
                quickBuild(ArgumentEnum.Image, propertiesConfig.getImage())
        );
    }

    public static <T> CheckEntry<T> quickBuild(ArgumentEnum argumentEnum,CheckRule<T> checkRule){
        return CheckEntry.quickBuildDefaultCheckEntry(argumentEnum.checkName, (Class<T>) argumentEnum.parameterClass, checkRule::check);
    }
}
