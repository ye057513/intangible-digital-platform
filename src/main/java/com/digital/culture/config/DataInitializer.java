package com.digital.culture.config;

import com.digital.culture.entity.Material;
import com.digital.culture.entity.Video;
import com.digital.culture.entity.CultureCategory;
import com.digital.culture.entity.IntangibleCulture;
import com.digital.culture.mapper.MaterialMapper;
import com.digital.culture.mapper.VideoMapper;
import com.digital.culture.mapper.CultureCategoryMapper;
import com.digital.culture.mapper.IntangibleCultureMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.util.Date;
import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger logger = LoggerFactory.getLogger(DataInitializer.class);

    private final VideoMapper videoMapper;
    private final MaterialMapper materialMapper;
    private final CultureCategoryMapper cultureCategoryMapper;
    private final IntangibleCultureMapper cultureMapper;
    private final JdbcTemplate jdbcTemplate;

    public DataInitializer(VideoMapper videoMapper, MaterialMapper materialMapper,
            CultureCategoryMapper cultureCategoryMapper, IntangibleCultureMapper cultureMapper, DataSource dataSource) {
        this.videoMapper = videoMapper;
        this.materialMapper = materialMapper;
        this.cultureCategoryMapper = cultureCategoryMapper;
        this.cultureMapper = cultureMapper;
        this.jdbcTemplate = new JdbcTemplate(dataSource);
    }

    @Override
    public void run(String... args) throws Exception {
        logger.info("=== 开始初始化示例数据 ===");

        fixDatabaseSchema();
        initCategories();
        initCultures();
        initVideos();
        initMaterials();

        logger.info("=== 示例数据初始化完成 ===");
    }

    private void fixDatabaseSchema() {
        try {
            logger.info("正在检查数据库表结构...");

            // 检查并修复 chat_message 表
            fixChatMessageTable();

            // 检查并修复 material 表
            fixMaterialTable();

            // 检查并修复 intangible_culture 表
            fixCultureTable();

            // 检查并创建 favorite 表
            createFavoriteTable();

            // 检查并修复 chat_room 表
            fixChatRoomTable();

            logger.info("✅ 数据库表结构检查完成");
        } catch (Exception e) {
            logger.error("❌ 数据库表结构检查失败", e);
        }
    }

    private void fixChatRoomTable() {
        try {
            // 检查 room_code 字段是否存在
            List<?> columns = jdbcTemplate.queryForList(
                    "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'chat_room' AND COLUMN_NAME = 'room_code'");

            if (columns.isEmpty()) {
                logger.info("正在添加 chat_room.room_code 字段...");
                jdbcTemplate.execute(
                        "ALTER TABLE chat_room ADD COLUMN room_code VARCHAR(20) DEFAULT NULL COMMENT '房间ID号（6位数字）' AFTER status");
                logger.info("✅ chat_room.room_code 字段添加成功");
            } else {
                logger.info("chat_room.room_code 字段已存在");
            }

            // 为没有 room_code 的房间生成唯一ID
            List<?> roomsWithoutCode = jdbcTemplate.queryForList(
                    "SELECT id FROM chat_room WHERE room_code IS NULL OR room_code = ''");
            if (!roomsWithoutCode.isEmpty()) {
                logger.info("正在为 {} 个房间生成房间ID...", roomsWithoutCode.size());
                int index = 0;
                for (Object room : roomsWithoutCode) {
                    int roomId = ((java.util.Map<?, ?>) room).get("id") instanceof Long
                            ? ((Long) ((java.util.Map<?, ?>) room).get("id")).intValue()
                            : (Integer) ((java.util.Map<?, ?>) room).get("id");
                    String roomCode = String.valueOf(100000 + (roomId * 111) % 900000);
                    jdbcTemplate.update("UPDATE chat_room SET room_code = ? WHERE id = ?", roomCode, roomId);
                    index++;
                }
                logger.info("✅ 已为 {} 个房间生成房间ID", index);
            } else {
                logger.info("所有房间已有房间ID");
            }
        } catch (Exception e) {
            logger.warn("⚠️ 修复 chat_room 表失败: " + e.getMessage());
        }
    }

    private void createFavoriteTable() {
        try {
            List<?> tables = jdbcTemplate.queryForList(
                    "SELECT TABLE_NAME FROM INFORMATION_SCHEMA.TABLES WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'favorite'");

            if (tables.isEmpty()) {
                logger.info("正在创建 favorite 表...");
                jdbcTemplate.execute("CREATE TABLE favorite (" +
                        "id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID'," +
                        "user_id BIGINT NOT NULL COMMENT '用户ID'," +
                        "type INT NOT NULL COMMENT '收藏类型:1非遗项目,2传承人,3视频,4材料'," +
                        "target_id BIGINT NOT NULL COMMENT '目标ID'," +
                        "create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间'," +
                        "UNIQUE KEY uk_user_target (user_id, type, target_id)" +
                        ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='收藏表'");
                logger.info("✅ favorite 表创建成功");
            } else {
                logger.info("favorite 表已存在");
            }
        } catch (Exception e) {
            logger.warn("⚠️ 创建 favorite 表失败（可能表已存在）: " + e.getMessage());
        }
    }

    private void fixCultureTable() {
        try {
            // 检查 category_id 字段是否存在
            List<?> columns = jdbcTemplate.queryForList(
                    "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'intangible_culture' AND COLUMN_NAME = 'category_id'");

            if (columns.isEmpty()) {
                logger.info("正在添加 intangible_culture.category_id 字段...");
                jdbcTemplate.execute(
                        "ALTER TABLE intangible_culture ADD COLUMN category_id BIGINT DEFAULT NULL COMMENT '关联分类ID' AFTER view_count");
                logger.info("✅ intangible_culture.category_id 字段添加成功");
            } else {
                logger.info("intangible_culture.category_id 字段已存在");
            }
        } catch (Exception e) {
            logger.warn("⚠️ 修复 intangible_culture 表失败（可能表不存在或字段已存在）: " + e.getMessage());
        }
    }

    private void initCategories() {
        try {
            List<CultureCategory> existingCategories = cultureCategoryMapper.selectAll();
            if (existingCategories != null && !existingCategories.isEmpty()) {
                logger.info("分类数据已存在: {} 条", existingCategories.size());
                return;
            }

            logger.info("正在初始化分类数据...");

            // 大类别分类
            String[] categoryNames = {
                    "民间艺术",
                    "传统戏剧",
                    "传统技艺",
                    "传统医药",
                    "民俗",
                    "传统音乐",
                    "传统舞蹈",
                    "传统美术"
            };

            for (int i = 0; i < categoryNames.length; i++) {
                CultureCategory category = new CultureCategory();
                category.setName(categoryNames[i]);
                category.setParentId(0L);
                category.setLevel(1);
                category.setSortOrder(i + 1);
                category.setStatus(1);
                cultureCategoryMapper.insert(category);
            }

            logger.info("✅ 分类数据初始化完成: {} 条", categoryNames.length);
        } catch (Exception e) {
            logger.error("❌ 初始化分类数据失败", e);
        }
    }

    private void initCultures() {
        try {
            List<IntangibleCulture> existingCultures = cultureMapper.selectAll();
            if (existingCultures != null && !existingCultures.isEmpty()) {
                logger.info("非遗项目数据已存在: {} 条", existingCultures.size());
                return;
            }

            logger.info("正在初始化非遗项目数据...");

            // 非遗项目数据，包含名称、类型、简介、分类ID、封面URL
            String[][] cultures = {
                    { "剪纸", "民间艺术", "中国民间传统装饰艺术", "1",
                            "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=traditional%20chinese%20paper%20cutting%20art%20with%20red%20paper%20and%20scissors%20folk%20craft&image_size=portrait_4_3" },
                    { "刺绣", "传统美术", "用绣针引彩线在织物上刺绣", "8",
                            "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=traditional%20chinese%20embroidery%20art%20silk%20fabric%20colorful%20thread%20craft&image_size=portrait_4_3" },
                    { "京剧", "传统戏剧", "中国五大戏曲剧种之首", "2",
                            "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=beijing%20opera%20chinese%20traditional%20theater%20costume%20performance&image_size=portrait_4_3" },
                    { "昆曲", "传统戏剧", "百戏之祖", "2",
                            "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=kunqu%20opera%20traditional%20chinese%20opera%20elegant%20performance&image_size=portrait_4_3" },
                    { "景泰蓝", "传统技艺", "特种金属工艺品", "3",
                            "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cloisonne%20enamel%20traditional%20chinese%20craft%20colorful%20metal%20art&image_size=portrait_4_3" },
                    { "端午节", "民俗", "中国四大传统节日之一", "5",
                            "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=chinese%20dragon%20boat%20festival%20traditional%20zongzi%20rice%20dumplings&image_size=portrait_4_3" },
                    { "古琴", "传统音乐", "四艺之首", "6",
                            "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=guqin%20ancient%20chinese%20string%20instrument%20traditional%20music&image_size=portrait_4_3" },
                    { "龙泉青瓷", "传统技艺", "瓷器中的翡翠", "3",
                            "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=longquan%20celadon%20porcelain%20chinese%20traditional%20ceramic%20jade%20green&image_size=portrait_4_3" },
                    { "苏绣", "传统美术", "四大名绣之一", "8",
                            "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=suzhou%20embroidery%20chinese%20traditional%20silk%20art%20delicate%20craft&image_size=portrait_4_3" },
                    { "太极拳", "传统医药", "中国传统武术", "4",
                            "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tai%20chi%20chinese%20martial%20arts%20traditional%20exercise%20meditation&image_size=portrait_4_3" }
            };

            for (String[] cult : cultures) {
                IntangibleCulture culture = new IntangibleCulture();
                culture.setName(cult[0]);
                culture.setType(cult[1]);
                culture.setIntro(cult[2]);
                culture.setCategoryId(Long.parseLong(cult[3]));
                culture.setCoverUrl(cult[4]);
                culture.setStatus(1);
                culture.setViewCount(0);
                culture.setCreateTime(new Date());
                culture.setUpdateTime(new Date());
                cultureMapper.insert(culture);
            }

            logger.info("✅ 非遗项目数据初始化完成: {} 条", cultures.length);
        } catch (Exception e) {
            logger.error("❌ 初始化非遗项目数据失败", e);
        }
    }

    private void fixChatMessageTable() {
        try {
            // 检查 sender_role 字段是否存在
            List<?> columns = jdbcTemplate.queryForList(
                    "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'chat_message' AND COLUMN_NAME = 'sender_role'");

            if (columns.isEmpty()) {
                logger.info("正在添加 chat_message.sender_role 字段...");
                jdbcTemplate.execute(
                        "ALTER TABLE chat_message ADD COLUMN sender_role INT DEFAULT 1 COMMENT '发送者系统角色：1-普通用户，2-传承人，3-管理员' AFTER sender_name");
                logger.info("✅ chat_message.sender_role 字段添加成功");
            } else {
                logger.info("chat_message.sender_role 字段已存在");
            }
        } catch (Exception e) {
            logger.warn("⚠️ 修复 chat_message 表失败（可能表不存在或字段已存在）: " + e.getMessage());
        }
    }

    private void fixMaterialTable() {
        try {
            // 检查 material_usage 字段是否存在
            List<?> columns = jdbcTemplate.queryForList(
                    "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'material' AND COLUMN_NAME = 'material_usage'");

            if (columns.isEmpty()) {
                logger.info("正在添加 material.material_usage 字段...");
                jdbcTemplate.execute(
                        "ALTER TABLE material ADD COLUMN material_usage VARCHAR(500) DEFAULT NULL COMMENT '用途' AFTER culture_id");
                logger.info("✅ material.material_usage 字段添加成功");
            }

            // 检查 material_description 字段是否存在
            columns = jdbcTemplate.queryForList(
                    "SELECT COLUMN_NAME FROM INFORMATION_SCHEMA.COLUMNS WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = 'material' AND COLUMN_NAME = 'material_description'");

            if (columns.isEmpty()) {
                logger.info("正在添加 material.material_description 字段...");
                jdbcTemplate.execute(
                        "ALTER TABLE material ADD COLUMN material_description TEXT COMMENT '详细描述' AFTER material_usage");
                logger.info("✅ material.material_description 字段添加成功");
            }
        } catch (Exception e) {
            logger.warn("⚠️ 修复 material 表失败（可能表不存在或字段已存在）: " + e.getMessage());
        }
    }

    private void initVideos() {
        try {
            List<Video> existingVideos = videoMapper.selectAll();
            if (existingVideos != null && !existingVideos.isEmpty()) {
                logger.info("视频数据已存在: {} 条", existingVideos.size());
                return;
            }

            logger.info("正在初始化视频数据...");

            String[] titles = {
                    "剪纸基础入门教程",
                    "苏绣针法详解 - 平绣篇",
                    "京剧脸谱绘制技艺",
                    "昆曲《牡丹亭》选段赏析",
                    "景泰蓝制作工艺全流程",
                    "古琴演奏基础指法",
                    "龙泉青瓷烧制技术",
                    "太极拳二十四式教学",
                    "端午节粽子包法大全",
                    "刺绣图案设计入门",
                    "皮影戏表演艺术",
                    "中医针灸基础理论"
            };

            String[] descriptions = {
                    "从零开始学习剪纸艺术，掌握基本折纸和剪裁技巧",
                    "详细讲解苏绣平绣技法，适合初学者入门学习",
                    "国家级传承人亲授京剧脸谱绘制全过程",
                    "经典昆曲唱段解析，感受中国戏曲之美",
                    "探访景泰蓝工坊，揭秘掐丝珐琅的精湛工艺",
                    "学习古琴基本指法和经典曲目《流水》",
                    "千年青瓷烧制秘技，从制坯到入窑全程记录",
                    "简化太极拳套路教学，强身健体首选",
                    "南北粽子包法大比拼，甜粽咸粽总有一款适合你",
                    "学习传统刺绣图案设计原理和色彩搭配技巧",
                    "了解皮影戏的历史渊源和操作技巧",
                    "传承千年的中医智慧，了解人体经络和穴位"
            };

            String[] videoUrls = {
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=paper%20cutting%20art%20tutorial%20video&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=su%20embroidery%20technique%20tutorial&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=beijing%20opera%20face%20painting%20tutorial&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=kunqu%20opera%20peony%20pavilion%20performance&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=cloisonne%20making%20process&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=guqin%20playing%20basic%20fingerings&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=longquan%20celadon%20firing%20technique&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=tai%20chi%2024%20form%20tutorial&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=zongzi%20making%20tutorial&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=embroidery%20pattern%20design%20tutorial&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=shadow%20puppet%20performance%20art&image_size=landscape_16_9",
                    "https://trae-api-cn.mchost.guru/api/ide/v1/text_to_image?prompt=traditional%20chinese%20medicine%20acupuncture&image_size=landscape_16_9"
            };

            for (int i = 0; i < titles.length; i++) {
                Video video = new Video();
                video.setTitle(titles[i]);
                video.setVideoUrl(videoUrls[i]);
                video.setCoverUrl(videoUrls[i]);
                video.setStatus(1);
                video.setDescription(descriptions[i]);
                video.setCreateTime(new Date());
                videoMapper.insert(video);
            }

            logger.info("✅ 视频数据初始化完成: {} 条", titles.length);
        } catch (Exception e) {
            logger.error("❌ 初始化视频数据失败", e);
        }
    }

    private void initMaterials() {
        try {
            List<Material> existingMaterials = materialMapper.selectAll();
            if (existingMaterials != null && !existingMaterials.isEmpty()) {
                logger.info("材料数据已存在: {} 条", existingMaterials.size());
                return;
            }

            logger.info("正在初始化材料数据...");

            String[][] materials = {
                    { "宣纸", "剪纸、书法、国画创作的基础材料", "选用优质青檀皮和沙田稻草制成" },
                    { "红纸", "剪纸专用红色纸张", "采用特殊工艺染色的优质纸张" },
                    { "蚕丝线", "苏绣、湘绣等刺绣工艺的主要缝纫材料", "精选上等桑蚕丝捻制而成" },
                    { "缎面底料", "刺绣作品的载体面料", "采用真丝织造的平滑缎面织物" },
                    { "京剧脸谱颜料", "绘制京剧脸谱的专用矿物颜料", "由朱砂、石青等天然矿物研磨而成" },
                    { "铜胎", "景泰蓝制作的金属胎体", "采用纯度99.9%的紫铜板制成" },
                    { "掐丝", "景泰蓝工艺中用于粘焊图案轮廓的扁铜丝", "直径0.3-0.8mm的紫铜丝" },
                    { "珐琅釉料", "填充于掐丝轮廓内的彩色玻璃质涂料", "由石英、长石等原料配制" },
                    { "老杉木", "制作古琴琴身的主体木材", "选用树龄200年以上的天然枯死杉木" },
                    { "丝弦/钢弦", "古琴的发声部件", "传统使用蚕丝制成的丝弦" },
                    { "糯米粽叶", "包裹粽子的天然植物叶片", "选用新鲜宽大的箬竹叶片" },
                    { "五彩丝线", "制作香囊、编织五彩绳的彩色棉线", "红黄蓝绿紫五色代表五行相生" }
            };

            for (String[] mat : materials) {
                Material material = new Material();
                material.setName(mat[0]);
                material.setUsage(mat[1]);
                material.setDescription(mat[2]);
                material.setCreateTime(new Date());
                materialMapper.insert(material);
            }

            logger.info("✅ 材料数据初始化完成: {} 条", materials.length);
        } catch (Exception e) {
            logger.error("❌ 初始化材料数据失败", e);
        }
    }
}