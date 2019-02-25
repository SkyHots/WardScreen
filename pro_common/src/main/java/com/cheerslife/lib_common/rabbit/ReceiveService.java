package com.cheerslife.lib_common.rabbit;

import android.text.TextUtils;
import android.util.Log;

import com.cheerslife.lib_common.R;
import com.cheerslife.lib_common.rabbit.config.RabbitConfig;
import com.cheerslife.plat.Plat;
import com.cheerslife.utils.JsonUtils;
import com.cheerslife.utils.api.ResourcesUtils;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;
import com.rabbitmq.client.ShutdownListener;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.nio.charset.Charset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Timer;
import java.util.TimerTask;
import java.util.concurrent.TimeoutException;

public class ReceiveService implements IMQService {
    private ShutdownListener mConnectionListener = cause -> {
        Log.w(TAG, "ReceiveService: mConnection has shutdown");
//        reconnect();
    };
    private ShutdownListener mChannelListener = cause -> {
        Log.w(TAG, "ReceiveService: mChannel has shutdown");
//        reconnect();
    };

    private static final String TAG = "ReceiveService";
    private Connection connection;
    private Channel mChannel;
    private String consumerTag = "";

    private RabbitConfig mqManager;

    ReceiveService(RabbitConfig mqManager) {
        this.mqManager = mqManager;
    }

    private void startSubscribe() {
        mqManager.getReceiveExecutor().submit(() ->
                subscribe(
                        mqManager.getExchange(),
                        mqManager.getType(),
                        mqManager.getRotingKeyArray()));
    }

    List<HashMap> list = null;

    private void subscribe(String exchange, String type, List<String> routingKeyArray) {
        try {
            mChannel = connection.createChannel();
            mChannel.addShutdownListener(mChannelListener);
            mChannel.basicQos(1);
            mChannel.exchangeDeclare(exchange, type, true);
            String queueName = mChannel.queueDeclare().getQueue();
            for (int i = 0; i < routingKeyArray.size(); i++) {
                mChannel.queueBind(queueName, exchange, routingKeyArray.get(i));
            }
            DefaultConsumer consumer = new ReceiveConsumer(mChannel, this);
            new Timer().schedule(new TimerTask() {
                @Override
                public void run() {
                    Plat.handler.postDelayed(() -> {
                        if (list == null){
                            String res = ResourcesUtils.raw2String(R.raw.callin);
                            try {
                                list = JsonUtils.json2List(res, HashMap.class);
                            } catch (IOException e) {
                            }
                        }
                        HashMap hashMap = null;
                        for (HashMap m : list) {
                            boolean isCon = (boolean) m.get("has");
                            if (!isCon) {
                                m.put("has", true);
                                hashMap = m;
                                break;
                            }
                        }
                        if (hashMap == null)
                            return;
                        try {
                            consumer.handleDelivery(null, null, null,
                                    JsonUtils.mapToJson(hashMap).getBytes(Charset.forName("UTF-8")));
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }, 1 * 1000);
                }
            }, 10 * 1000, 3* 1000);

            consumerTag = consumer.getConsumerTag();
            mChannel.basicConsume(queueName, false, consumer);
            Log.d(TAG, "connect mq success");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void callback(String entity) {
        RabbitMQManager.getInstance().dispatchMessage(entity);
    }

    @Override
    public void connect(ConnectionFactory factory) throws IOException, TimeoutException {
        connection = getConnection(factory);
        connection.addShutdownListener(mConnectionListener);
        startSubscribe();
    }

    @Override
    public void disconnect() throws IOException, TimeoutException {
        if (connection == null || !connection.isOpen()) {
            return;
        }
        if (mChannel != null && !TextUtils.isEmpty(consumerTag)) {
            mChannel.basicCancel(consumerTag);
            mChannel.removeShutdownListener(mChannelListener);
            mChannel.abort();
            mChannel.close();
        }
        connection.removeShutdownListener(mConnectionListener);
        connection.abort();
        connection.close();
    }

    private static class ReceiveConsumer extends DefaultConsumer {
        private WeakReference<ReceiveService> mReference;

        /**
         * Constructs a new instance and records its association to the passed-in channel.
         *
         * @param channel the channel to which this consumer is attached
         */
        ReceiveConsumer(Channel channel, ReceiveService service) {
            super(channel);
            mReference = new WeakReference<>(service);
        }

        @Override
        public void handleDelivery(String consumerTag, Envelope envelope, AMQP.BasicProperties properties, byte[] body) {
            ReceiveService service = mReference.get();
            if (service == null) {
                Log.w(TAG, "handleDelivery: ReceiveService had been recycle");
                return;
            }
            try {
                Log.d(TAG, "handleDelivery: start");
//                service.mChannel.basicAck(envelope.getDeliveryTag(), false);
                String message = new String(body, "utf-8");
                Log.d(TAG, "handleDelivery:->  " + message);
                service.callback(message);
                Log.d(TAG, "handleDelivery: end");
            } catch (Exception e) {
                e.printStackTrace();
                Log.d(TAG, "handleDelivery: exception " + e.getMessage() + "  " + e.getCause());
            }
        }
    }

}
