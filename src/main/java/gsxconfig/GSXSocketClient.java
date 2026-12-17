package gsxconfig;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import org.apache.commons.net.SocketClient;

public class GSXSocketClient extends SocketClient {
    public InputStream getInputStream() {
        return this._input_;
    }

    public OutputStream getOutputStream() {
        return this._output_;
    }

    public void close() {
        try {
            this._input_.close();
            this._output_.close();
            this._socket_.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}
