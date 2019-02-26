package com.cheerslife.lib_common.rabbit;

import android.text.TextUtils;
import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.rabbit.config.RabbitConfig;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;
import com.rabbitmq.client.ShutdownListener;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.concurrent.TimeoutException;

public class ReceiveService implements IMQService {
    private ShutdownListener mConnectionListener = cause -> {
        if (LogLevel.LOG2)
            Log.w(TAG, "ReceiveService: mConnection has shutdown");
//        reconnect();
    };
    private ShutdownListener mChannelListener = cause -> {
        if (LogLevel.LOG2)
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
            consumerTag = consumer.getConsumerTag();
            mChannel.basicConsume(queueName, false, consumer);
            if (LogLevel.LOG2)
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
                if (LogLevel.LOG2)
                    Log.d(TAG, "handleDelivery: start");
                service.mChannel.basicAck(envelope.getDeliveryTag(), false);
                String message = new String(body, "utf-8");
                if (LogLevel.LOG2)
                    Log.d(TAG, "handleDelivery:->  " + message);
                service.callback(message);
                if (LogLevel.LOG2)
                    Log.d(TAG, "handleDelivery: end");
            } catch (Exception e) {
                e.printStackTrace();
                if (LogLevel.LOG2)
                    Log.d(TAG, "handleDelivery: exception " + e.getMessage() + "  " + e.getCause());
            }
        }
    }

}
