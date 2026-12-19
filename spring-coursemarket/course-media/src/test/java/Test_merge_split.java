import org.apache.commons.codec.digest.DigestUtils;
import org.junit.jupiter.api.Test;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.security.MessageDigest;
import java.util.*;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class Test_merge_split {

    private static final String SOURCE_FILE = "D:\\A重要的用户Lenovo\\Videos\\屏幕录制\\屏幕录制 2025-04-09 181323.mp4";
    private static final String WORK_DIR = "D:\\a.github\\intelligent-coursemarket\\spring-coursemarket\\course-media";
    private static final int CHUNK_SIZE = 4*1024 * 1024;



    @Test
    void split() throws Exception {
        File source = new File(SOURCE_FILE);
        String chunksFilePath = WORK_DIR;
        if (source.length() == 0) {
            throw new IllegalStateException("源文件为空: " + SOURCE_FILE);
        }
        long total = (long) Math.ceil(source.length() * 1.0 / CHUNK_SIZE);
        System.out.println("分片数量: " + total);

        //缓冲区大小
        byte[] b = new byte[CHUNK_SIZE];
        //使用RandomAccessFile访问文件
        RandomAccessFile raf_read = new RandomAccessFile(source, "r");
        //分块
        for (int i = 0; i < total; i++) {
            //创建分块文件
            File file = new File(chunksFilePath + File.separator + i);
            if(file.exists()){
                file.delete();
            }
            boolean newFile = file.createNewFile();
            if (newFile) {
                //向分块文件中写数据
                RandomAccessFile raf_write = new RandomAccessFile(file, "rw");
                int len = -1;
                while ((len = raf_read.read(b)) != -1) {
                    raf_write.write(b, 0, len);
                    if (file.length() >= CHUNK_SIZE) {
                        break;
                    }
                }
                raf_write.close();
                System.out.println("完成分块"+i);
            }

        }
        raf_read.close();

    }

    @Test
    void merge() throws Exception {
        //块文件目录
        File chunkFolder = new File(WORK_DIR);
        //原始文件
        File originalFile = new File(SOURCE_FILE);
        //分片数量
        long total = (long) Math.ceil(originalFile.length() * 1.0 / CHUNK_SIZE);

        //只取纯数字命名的分片文件, 避免把 pom.xml、src 等目录下的其它文件当成分片
        File[] fileArray = chunkFolder.listFiles((dir, name) -> name.matches("\\d+"));
        if (fileArray == null || fileArray.length != total) {
            throw new IllegalStateException("分片数量不正确, 期望 " + total + " 片, 实际 "
                    + (fileArray == null ? 0 : fileArray.length) + " 片");
        }
        // 转成集合，便于排序
        List<File> fileList = new ArrayList<>(Arrays.asList(fileArray));
        // 从小到大排序
        fileList.sort(Comparator.comparingInt(file -> Integer.parseInt(file.getName())));

        //合并文件
        File mergeFile = new File(WORK_DIR + File.separator + "1.mp4");
        //用于写文件, 已存在时先清空再写, 避免上次残留的尾部内容
        try (RandomAccessFile raf_write = new RandomAccessFile(mergeFile, "rw")) {
            raf_write.setLength(0);
            raf_write.seek(0);
            //缓冲区
            byte[] b = new byte[CHUNK_SIZE];
            //合并文件
            for (File chunkFile : fileList) {
                //读分片用只读模式
                try (RandomAccessFile raf_read = new RandomAccessFile(chunkFile, "r")) {
                    int len;
                    while ((len = raf_read.read(b)) != -1) {
                        raf_write.write(b, 0, len);
                    }
                }
                System.out.println("合并分片: " + chunkFile.getName());
            }
        }

        //校验文件
        try (FileInputStream fileInputStream = new FileInputStream(originalFile);
             FileInputStream mergeFileStream = new FileInputStream(mergeFile)) {
            //取出原始文件的md5
            String originalMd5 = DigestUtils.md5Hex(fileInputStream);
            //取出合并文件的md5进行比较
            String mergeFileMd5 = DigestUtils.md5Hex(mergeFileStream);
            assertEquals(originalMd5, mergeFileMd5, "合并文件 MD5 与原文件不一致");
        }
        System.out.println("合并文件成功: " + mergeFile.getAbsolutePath());
    }

}
