package com.campus.lab.service;

import com.campus.lab.common.BizException;
import com.campus.lab.common.Page;
import com.campus.lab.common.Row;
import com.campus.lab.common.Str;
import com.campus.lab.dao.ArticleDao;
import com.campus.lab.qa.SearchIndex;

import java.util.List;

/** 知识库：文章 CRUD + 检索索引缓存。 */
public final class KnowledgeService {

    /** 索引是懒加载的：文章一改就置空，下次查询时重建。 */
    private static volatile SearchIndex index;

    private KnowledgeService() {
    }

    public static SearchIndex index() {
        SearchIndex i = index;
        if (i == null) {
            synchronized (KnowledgeService.class) {
                i = index;
                if (i == null) {
                    i = SearchIndex.build(ArticleDao.publishedAll());
                    index = i;
                }
            }
        }
        return i;
    }

    public static void invalidate() {
        index = null;
    }

    public static Page<Row> page(String kw, String category, String status, int pageNo, int pageSize) {
        return ArticleDao.page(kw, category, status, pageNo, pageSize);
    }

    public static Row detail(long id) {
        Row a = ArticleDao.findById(id);
        if (a != null) {
            ArticleDao.incViews(id);
        }
        return a;
    }

    public static long save(Long id, String title, String category, String tags, String summary,
                            String content, String status, long authorId) {
        if (Str.blank(title)) {
            throw new BizException("标题不能为空");
        }
        if (Str.blank(content)) {
            throw new BizException("正文不能为空");
        }
        if (title.length() > 200) {
            throw new BizException("标题不能超过 200 字");
        }
        String cat = Str.blank(category) ? "未分类" : category.trim();
        String sum = Str.blank(summary) ? Str.cut(content, 120) : summary.trim();
        String st = "DRAFT".equals(status) ? "DRAFT" : "PUBLISHED";

        long newId;
        if (id == null || id <= 0) {
            newId = ArticleDao.insert(title.trim(), cat, Str.trim(tags), sum, content, authorId, st);
        } else {
            if (ArticleDao.findById(id) == null) {
                throw new BizException("文章不存在");
            }
            ArticleDao.update(id, title.trim(), cat, Str.trim(tags), sum, content, st);
            newId = id;
        }
        invalidate();
        return newId;
    }

    public static void delete(long id) {
        ArticleDao.delete(id);
        invalidate();
    }

    public static List<Row> categories() {
        return ArticleDao.categories();
    }

    public static List<Row> hot(int limit) {
        return ArticleDao.hot(limit);
    }

    public static List<Row> related(Row article, int limit) {
        if (article == null) {
            return List.of();
        }
        return ArticleDao.related(article.lng("id"), article.str("category"), limit);
    }

    public static long countPublished() {
        return ArticleDao.countByStatus("PUBLISHED");
    }
}
