package cn.lishiyuan.mapcustomer.domain;

import lombok.Data;
import org.springframework.data.domain.Page;

import java.util.List;

@Data
public class SimplePage<T>  {
    private int pageNum ;
    private int pageSize ;
    private long total ;
    private int pages ;
    private List<T> list ;

    public static <T> SimplePage<T> of(Page<T> page){
        SimplePage<T> simplePage = new SimplePage<>();
        simplePage.setPageNum(page.getNumber() + 1);
        simplePage.setPageSize(page.getSize());
        simplePage.setTotal(page.getTotalElements());
        simplePage.setPages(page.getTotalPages());
        simplePage.setList(page.getContent());
        return simplePage;
    }
}
