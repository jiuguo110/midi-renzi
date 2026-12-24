package cn.midi.renzi.ui;

import org.junit.runner.JUnitCore;
import org.junit.runner.Request;
import org.junit.runner.Result;
import org.junit.runner.notification.Failure;

/** 只跑一个测试：One 类名#方法名 */
public class One {
    public static void main(String[] a) throws Exception {
        String[] s = a[0].split("#"); Request r = s.length > 1 ? Request.method(Class.forName(s[0]), s[1]) : Request.aClass(Class.forName(s[0])); Result x = new JUnitCore().run(r);
        for (Failure f : x.getFailures()) System.out.println("失败 " + f.getTestHeader() + "\n" + f.getTrace());
        System.out.println((x.wasSuccessful() ? "✓ " : "✗ ") + a[0].replace("cn.midi.renzi.ui.", "") + (System.getProperty("only", "").isEmpty() ? "" : "（" + System.getProperty("only") + "）")); System.exit(x.wasSuccessful() && x.getRunCount() > 0 ? 0 : 1);
    }
}
