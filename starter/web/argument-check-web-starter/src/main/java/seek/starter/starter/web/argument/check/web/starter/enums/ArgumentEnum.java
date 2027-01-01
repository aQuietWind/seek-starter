package seek.starter.starter.web.argument.check.web.starter.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public enum ArgumentEnum{
    Phone(CheckEnum.Phone,String.class),
    Name(CheckEnum.Name,String.class),
    BigName(CheckEnum.BigName,String.class),
    Title(CheckEnum.Title,String.class),
    LittleText(CheckEnum.LittleText,String.class),
    ShortText(CheckEnum.ShortText,String.class),
    NormalText(CheckEnum.NormalText,String.class),
    MediumText(CheckEnum.MediumText,String.class),
    BigText(CheckEnum.BigText,String.class),
    SoBigText(CheckEnum.SoBigText,String.class),
    Introduce(CheckEnum.Introduce,String.class),
    Signature(CheckEnum.Signature,String.class),
    Description(CheckEnum.Description,String.class),
    RealAddress(CheckEnum.RealAddress,String.class),
    Password(CheckEnum.Password,String.class),
    Otp(CheckEnum.Otp,String.class),
    CommonId(CheckEnum.CommonId,Long.class),
    Start(CheckEnum.Start,Long.class),
    Need(CheckEnum.Need,Integer.class),
    Sex(CheckEnum.Sex,Integer.class),
    Cost(CheckEnum.Cost, Double.class),
    Soccer(CheckEnum.Soccer,Double.class),
    StartTime(CheckEnum.StartTime, LocalDateTime.class),
    EndTime(CheckEnum.EndTime, LocalDateTime.class),
    Image(CheckEnum.Image, MultipartFile.class),
    TxtFile(CheckEnum.TxtFile,String.class);


    public final String checkName;
    public final Class<?> parameterClass;

    public static class CheckEnum{
        public static final String Phone="phone";
        public static final String Name="name";
        public static final String BigName="bigName";
        public static final String Title="title";
        public static final String LittleText="littleText";
        public static final String ShortText="shortText";
        public static final String NormalText="normalText";
        public static final String MediumText="mediumText";
        public static final String BigText="bigText";
        public static final String SoBigText="soBigText";
        public static final String Introduce="introduce";
        public static final String Signature="signature";
        public static final String Description="description";
        public static final String RealAddress="realAddress";
        public static final String Password="password";
        public static final String CommonId="commonId";
        public static final String Start="start";
        public static final String Need="need";
        public static final String Sex="sex";
        public static final String Otp ="otp";
        public static final String Cost="cost";
        public static final String Soccer="soccer";
        public static final String StartTime="startTime";
        public static final String EndTime="endTime";
        public static final String Image="image";
        public static final String TxtFile="txtFile";
    }

}
