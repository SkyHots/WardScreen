package com.cheerslife.tv.pro_nursing.pojos.own;

import com.cheerslife.pojos.AbsKeyPojo;
import com.google.common.collect.Lists;

import java.io.Serializable;
import java.util.List;

/**
 * Author:rent
 * date:2018/11/9
 * des:
 */
public class Note extends AbsKeyPojo<String> implements Serializable {
    private String noteID;

    private String content;
    public Note(String content) {
        this.content = content;
    }
    @Override
    public String getID() {
        return noteID;
    }

    @Override
    public String getName() {
        return content;
    }

    static public List<Note> test() {
        List<Note> list = Lists.newArrayList();
        list.add(new Note("11月2日，济南护理学会在济南市中心医院成功举办了第二届护理技能专业委员会换届改选暨学术交流培训班，全市约200名护理骨干参会学习"));
        list.add(new Note("守护》由杨浦区福利院内90后护老者本色唱演，其中MV的情节也都取材于护理员的真实经历"));
        list.add(new Note("学术会邀请了山东大学齐鲁医学院研究生处处长曹枫林、北京清华长庚医院护理部副主任赵文静"));
        list.add(new Note("学术交流会设置了山东省护理技能大赛及山东省医院品管圈大赛获奖项目展示"));
        list.add(new Note("10月31日下午，一场小型的老年服务与管理专场招聘会在杭师大钱江学院举行。参加此次招聘会的企业既有我省基础养老服务机构，也有像高端养老服务企业和涉及护理内容的企业。"));
        list.add(new Note("目前，我国的养老护理行业还处于早期发育阶段，撑起护理员工作的主体是一批具有不同工作背景的60后、70后，甚少有年轻人或大学毕业生愿意加入到这个行业。“身边一起来实习的同学们，大部分实习了一周都吓得走了，能坚持下来继续干的少之又少。”罗鑫透露，目前福利院中90后的护理员有近30人，大家都是对老人们发自内心的热爱。"));
        list.add(new Note("关于加快推进本市养老护理人员队伍建设"));
        list.add(new Note("福利院里，更多的是像徐永梅一样的70后"));
        return list;
    }
}
