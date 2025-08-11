package cn.lishiyuan.mapcustomer.service;

import cn.idev.excel.FastExcel;
import cn.idev.excel.annotation.ExcelProperty;
import cn.lishiyuan.mapcustomer.config.biz.AbstractService;
import cn.lishiyuan.mapcustomer.entity.AmapAddress;
import cn.lishiyuan.mapcustomer.entity.AmapPoi;
import cn.lishiyuan.mapcustomer.repository.AmapAddressRepository;
import cn.lishiyuan.mapcustomer.repository.AmapPoiRepository;
import cn.lishiyuan.mapcustomer.utils.IdGenerator;
import jakarta.annotation.Resource;
import jakarta.persistence.Column;
import jakarta.persistence.Id;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.io.File;
import java.time.LocalDateTime;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

@Slf4j
@Service
public class ImportService extends AbstractService {

    @Resource
    private AmapPoiRepository amapPoiRepository;
    @Resource
    private AmapAddressRepository amapAddressRepository;

    @Data
    public static class Poi{
        @ExcelProperty("序号")
        private Integer num;

        @ExcelProperty("NEW_TYPE")
        private String code;

        @ExcelProperty("大类")
        private String bigCat;

        @ExcelProperty("中类")
        private String midCat;

        @ExcelProperty("小类")
        private String subCat;

        @ExcelProperty("Big Category")
        private String bigCatEn;


        @ExcelProperty("Mid  Category")
        private String midCatEn;


        @ExcelProperty("Sub Category")
        private String subCatEn;
    }

    @Data
    public static class City{
        @ExcelProperty("中文名")
        private String name;

        @ExcelProperty("adcode")
        private String adCode;

        @ExcelProperty("citycode")
        private String cityCode;
    }

    // 导入高德POI对照表
    public void importAmapPoi(File file) {
        // 读取表格
        List<Poi> objects = FastExcel.read(file).autoCloseStream(true).head(Poi.class).sheet(0).doReadSync();

        // 解析数据,格式是每两位code分别是大类 中类 小类
        Map<String, Long> poiId = new HashMap<>();

        List<AmapPoi> amapPois = objects.stream().map(p -> {
            AmapPoi amapPoi = new AmapPoi();
            String bigCatCode = p.code.substring(0, 2);
            String midCatCode = p.code.substring(2, 4);
            String subCatCode = p.code.substring(4);

            amapPoi.setCode(p.code);
            amapPoi.setId(IdGenerator.snowFlakeId());
            amapPoi.setCreateTime(LocalDateTime.now());
            amapPoi.setDel(false);

            poiId.put(amapPoi.getCode(),amapPoi.getId());
            // 1\2\3 大类 中类 小类
            int level;

            if (Objects.equals(midCatCode, "00")) {
                // 没有中类当前类目是大类
                level = 1;
                amapPoi.setCat(p.bigCat);
                amapPoi.setCatEn(p.bigCatEn);
                amapPoi.setLevel(level);
                // 大类
                amapPoi.setBigCatEn(p.bigCatEn);
                amapPoi.setBigCat(p.bigCat);
                amapPoi.setBigCatId(amapPoi.getId());
                amapPoi.setBigCatCode(amapPoi.getCode());

            } else if (Objects.equals(subCatCode, "00")) {
                // 有中类，没有小类 当前类目是中类
                level = 2;
                amapPoi.setCat(p.midCat);
                amapPoi.setCatEn(p.midCatEn);
                amapPoi.setLevel(level);
                // 大类
                amapPoi.setBigCatEn(p.bigCatEn);
                amapPoi.setBigCat(p.bigCat);
                amapPoi.setBigCatCode(bigCatCode + "0000");
                // 中类
                amapPoi.setMidCatEn(p.midCatEn);
                amapPoi.setMidCat(p.midCat);
                amapPoi.setMidCatCode(amapPoi.getCode());
                amapPoi.setMidCatId(amapPoi.getId());

                // 父级
                amapPoi.setParentCatEn(amapPoi.getBigCatEn());
                amapPoi.setParentCat(amapPoi.getCat());
                amapPoi.setParentCatCode(amapPoi.getBigCatCode());

            } else {
                // 有中类，有小类 当前类目是小
                level = 3;
                amapPoi.setCat(p.subCat);
                amapPoi.setCatEn(p.subCatEn);
                amapPoi.setLevel(level);
                // 大类
                amapPoi.setBigCatEn(p.bigCatEn);
                amapPoi.setBigCat(p.bigCat);
                amapPoi.setBigCatCode(bigCatCode + "0000");
                // 中类
                amapPoi.setMidCatEn(p.midCatEn);
                amapPoi.setMidCat(p.midCat);
                amapPoi.setMidCatCode(bigCatCode + midCatCode + "00");

                // 小类
                amapPoi.setSubCatEn(p.subCatEn);
                amapPoi.setSubCat(p.subCat);
                amapPoi.setSubCatCode(amapPoi.getCode());
                amapPoi.setSubCatId(amapPoi.getId());

                // 父级
                amapPoi.setParentCatEn(amapPoi.getMidCatEn());
                amapPoi.setParentCat(amapPoi.getMidCat());
                amapPoi.setParentCatCode(amapPoi.getMidCatCode());
            }

            return amapPoi;
        }).toList();


        amapPois.forEach(amapPoi -> {
            // 补全父级id
            if(StringUtils.isNotBlank(amapPoi.getParentCatCode()) && Objects.isNull(amapPoi.getParentCatId())){
                Long id = poiId.get(amapPoi.getParentCatCode());
                amapPoi.setParentCatId(id);
            }
            // 补全中类
            if(StringUtils.isNotBlank(amapPoi.getMidCatCode()) && Objects.isNull(amapPoi.getMidCatId())){
                Long id = poiId.get(amapPoi.getMidCatCode());
                amapPoi.setMidCatId(id);
            }

            // 补全大类
            if(StringUtils.isNotBlank(amapPoi.getBigCatCode()) && Objects.isNull(amapPoi.getBigCatId())) {
                Long id = poiId.get(amapPoi.getBigCatCode());
                amapPoi.setBigCatId(id);
            }
        });

        amapAddressRepository.deleteAll();
        // 写入数据
        amapPoiRepository.saveAllAndFlush(amapPois);
    }

    // 导入高德地址表
    public void importAmapAddress(File file) {
        // 读取表格
        List<City> objects = FastExcel.read(file).autoCloseStream(true).head(City.class).sheet(0).doReadSync();
        // 处理数据
        // adcode
        Map<String,AmapAddress> adcodeId = new HashMap<>();

        /**
         * 01～20、51～80表示市辖区、地区（自治州、盟）辖县级市、市辖特区以及省（自治区）直辖县级行政区划中的县级市，01一般不被市辖区使用；
         * 21～50表示县、自治县、旗、自治旗、林区；
         * 81～99表示省（自治区）辖县级市。 [3]
         */

        List<AmapAddress> amapAddresses = new ArrayList<>();
        for (City a : objects) {
            if("中华人民共和国".equals(a.getName())){
                continue;
            }
            String provinceCode =  a.adCode.substring(0, 2);
            String cityCode = a.adCode.substring(2, 4);
            String districtCode = a.adCode.substring(4);

            AmapAddress amapAddress = new AmapAddress();
            amapAddresses.add(amapAddress);

            amapAddress.setAdcode(a.adCode);
            amapAddress.setId(IdGenerator.snowFlakeId());
            amapAddress.setName(a.name);
            amapAddress.setCitycode(a.cityCode);

            adcodeId.put(a.adCode, amapAddress);

            // 1\2\3 大类 中类 小类
            int level;

            // 大于70说明是港澳台
            if(Integer.parseInt(provinceCode) > 70){
                System.out.println("===处理港澳台===");
                // 港澳台其中间的两位也是00
                if(Objects.equals(districtCode,"00")){
                    // 直接是省级别区划
                    // 省份
                    level = 1;
                    amapAddress.setProvince(amapAddress.getName());
                    amapAddress.setProvinceAdcode(amapAddress.getAdcode());
                    amapAddress.setProvinceId(amapAddress.getId());
                    amapAddress.setLevel(level);

                }else {
                    // 地区
                    // 有中类，有小类 当前类目是小
                    level = 3;
                    amapAddress.setDistrict(amapAddress.getName());
                    amapAddress.setDistrictAdcode(amapAddress.getAdcode());
                    amapAddress.setDistrictId(amapAddress.getId());
                    amapAddress.setLevel(level);

                    // 大类;
                    amapAddress.setProvinceAdcode(provinceCode + "0000");
                    // 中类
                    amapAddress.setCityAdcode(provinceCode + cityCode + "00");

                    // 父级
                    amapAddress.setParentAdcode(amapAddress.getCityAdcode());

                }

            }else if (Objects.equals(cityCode, "00")) {
                // 省份
                level = 1;
                amapAddress.setProvince(amapAddress.getName());
                amapAddress.setProvinceAdcode(amapAddress.getAdcode());
                amapAddress.setProvinceId(amapAddress.getId());
                amapAddress.setLevel(level);

            } else if (Objects.equals(districtCode, "00")) {
                // 有中类，没有小类 当前类目是中类
                level = 2;
                amapAddress.setCity(amapAddress.getName());
                amapAddress.setCityAdcode(amapAddress.getAdcode());
                amapAddress.setCityId(amapAddress.getId());
                amapAddress.setLevel(level);
                // 大类
                amapAddress.setProvinceAdcode(provinceCode+"0000");

                // 父级
                amapAddress.setParentAdcode(amapAddress.getProvinceAdcode());

            } else {
                // 有中类，有小类 当前类目是小
                level = 3;
                amapAddress.setDistrict(amapAddress.getName());
                amapAddress.setDistrictAdcode(amapAddress.getAdcode());
                amapAddress.setDistrictId(amapAddress.getId());
                amapAddress.setLevel(level);

                // 大类;
                amapAddress.setProvinceAdcode(provinceCode + "0000");
                // 中类
                amapAddress.setCityAdcode(provinceCode + cityCode + "00");

                // 父级
                amapAddress.setParentAdcode(amapAddress.getCityAdcode());
            }


        }

        amapAddresses.forEach(address -> {

            // 补全pavance
            if(StringUtils.isNotBlank(address.getProvinceAdcode()) && Objects.isNull(address.getProvinceId())){
                AmapAddress amapAddress = adcodeId.get(address.getProvinceAdcode());
                address.setProvinceId(amapAddress.getId());
                address.setProvince(amapAddress.getName());
            }

            // 补全父级id
            if(StringUtils.isNotBlank(address.getParentAdcode()) && Objects.isNull(address.getParentId())){
                // 直辖市 省市同级
                AmapAddress amapAddress = adcodeId.get(address.getParentAdcode());
                if(Objects.nonNull(amapAddress)){
                    address.setParentId(amapAddress.getId());
                    address.setParent(amapAddress.getName());
                }else {
                    // 获取省级
                    amapAddress = adcodeId.get(address.getProvinceAdcode());
                    address.setParentId(amapAddress.getId());
                    address.setParent(amapAddress.getName());
                    address.setParentAdcode(amapAddress.getAdcode());
                }
            }


            // 补全city
            if(StringUtils.isNotBlank(address.getCityAdcode()) && Objects.isNull(address.getCityId())){
                AmapAddress amapAddress = adcodeId.get(address.getCityAdcode());
                if(Objects.nonNull(amapAddress)){
                    address.setCityId(amapAddress.getId());
                    address.setCity(amapAddress.getName());
                }else {
                    // 获取省级
                    amapAddress = adcodeId.get(address.getProvinceAdcode());
                    address.setCityId(amapAddress.getId());
                    address.setCity(amapAddress.getName());
                    address.setCityAdcode(amapAddress.getAdcode());
                }
            }
        });
        amapAddressRepository.deleteAll();
        // 写入数据
        amapAddressRepository.saveAllAndFlush(amapAddresses);

    }


    @Data
    public static class PoiNode{
        private Long id;
        private String code;
        private String cat;
        private String catEn;
        private int level;
        private List<PoiNode> children = new ArrayList<>();
    }

    public List<PoiNode> allTypes(){
        // 大中小类构成树
        List<AmapPoi> all = amapPoiRepository.findAll();
        if(CollectionUtils.isEmpty(all)){
            return Collections.emptyList();
        }
        // 去除Level >= 3的，也就是类似中国石油加油站，肯德基这样的具体类目
//        all= all.stream().filter(poi -> poi.getLevel() <3 ).toList();

        List<PoiNode> roots = new ArrayList<>();
        // 构建映射
        Map<Long, PoiNode> nodeMap = all.stream().map(d -> {
            PoiNode poiNode = new PoiNode();
            poiNode.setId(d.getId());
            poiNode.setCode(d.getCode());
            poiNode.setCat(d.getCat());
            poiNode.setCatEn(d.getCatEn());
            poiNode.setLevel(d.getLevel());
            return poiNode;
        }).collect(Collectors.toMap(PoiNode::getId, Function.identity()));

        for (AmapPoi amapPoi : all) {
            Long id = amapPoi.getId();
            Long parentCatId = amapPoi.getParentCatId();
            PoiNode poiNode = nodeMap.get(id);
            if(Objects.isNull(parentCatId)){
                roots.add(poiNode);
            }else {
                PoiNode parentNode = nodeMap.get(parentCatId);
                if (parentNode != null) {
                    parentNode.getChildren().add(poiNode);
                }
            }

        }

        return roots;
    }

    @Data
    public static class AddressCode{
        private Long id;
        private String name;
        private String adcode;
        private int level;
        private List<AddressCode> children = new ArrayList<>();
    }

    public List<AddressCode> allAddress(){
        // 大中小类构成树
        List<AmapAddress> all = amapAddressRepository.findAll();
        if(CollectionUtils.isEmpty(all)){
            return Collections.emptyList();
        }

        // 去除Level >= 3的,也就是去除区及以下的地址
//        all= all.stream().filter(d -> d.getLevel() <3 ).toList();


        List<AddressCode> roots = new ArrayList<>();
        // 构建映射
        Map<Long, AddressCode> nodeMap = all.stream().map(d -> {
            AddressCode poiNode = new AddressCode();
            poiNode.setId(d.getId());
            poiNode.setName(d.getName());
            poiNode.setAdcode(d.getAdcode());
            poiNode.setLevel(d.getLevel());
            return poiNode;
        }).collect(Collectors.toMap(AddressCode::getId, Function.identity()));

        for (AmapAddress amapPoi : all) {
            Long id = amapPoi.getId();
            Long parentId = amapPoi.getParentId();
            AddressCode poiNode = nodeMap.get(id);
            if(Objects.isNull(parentId)){
                roots.add(poiNode);
            }else {
                AddressCode parentNode = nodeMap.get(parentId);
                if (parentNode != null) {
                    parentNode.getChildren().add(poiNode);
                }
            }

        }

        return roots;

    }

}
