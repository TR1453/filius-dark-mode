// Filius Dark Mode launcher. GPLv2 or GPLv3, like the accompanying project.
using System;
using System.Diagnostics;
using System.IO;
using System.Text;
using System.Windows.Forms;

internal static class Launcher
{
    // Windows command-line quoting, including trailing slashes and embedded quotes.
    private static string Quote(string value)
    {
        var result = new StringBuilder("\"");
        int slashes = 0;
        foreach (char character in value)
        {
            if (character == '\\') { slashes++; continue; }
            if (character == '"') result.Append('\\', slashes * 2 + 1);
            else result.Append('\\', slashes);
            result.Append(character);
            slashes = 0;
        }
        result.Append('\\', slashes * 2);
        return result.Append('"').ToString();
    }

    [STAThread]
    private static int Main(string[] args)
    {
        try
        {
            string root = AppDomain.CurrentDomain.BaseDirectory.TrimEnd(Path.DirectorySeparatorChar);
            string java = Path.Combine(root, "java-runtime", "bin", "javaw.exe");
            string jar = Path.Combine(root, "filius.jar");
            if (!File.Exists(java) || !File.Exists(jar))
                throw new FileNotFoundException("Die Installation ist unvollstaendig. Bitte Filius Dark Mode erneut installieren.");
            var arguments = new StringBuilder();
            arguments.Append(Quote("-Duser.dir=" + root));
            if (File.Exists(Path.Combine(root, "portable.flag"))) {
                string data = Path.Combine(root, "data");
                Directory.CreateDirectory(data);
                arguments.Append(" ").Append(Quote("-Duser.home=" + data));
            }
            arguments.Append(" -cp ").Append(Quote(jar + ";" + root + ";" + Path.Combine(root, "lib", "*")));
            arguments.Append(" filius.Main");
            foreach (string argument in args) arguments.Append(" ").Append(Quote(argument));
            Process.Start(new ProcessStartInfo(java, arguments.ToString()) {
                WorkingDirectory = root, UseShellExecute = false
            });
            return 0;
        }
        catch (Exception exception)
        {
            MessageBox.Show(exception.Message, "Filius Dark Mode", MessageBoxButtons.OK, MessageBoxIcon.Error);
            return 1;
        }
    }
}
