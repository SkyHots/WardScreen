package com.cheerslife.lib_common.rabbit;

import android.text.TextUtils;
import android.util.Log;

import com.cheerslife.LogLevel;
import com.cheerslife.lib_common.rabbit.config.RabbitConfig;
import com.cheerslife.lib_common.utils.LogFile;
import com.cheerslife.utils.api.ToastUtils;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;
import com.rabbitmq.client.Recoverable;
import com.rabbitmq.client.RecoveryListener;
import com.rabbitmq.client.ShutdownListener;

import java.io.IOException;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.concurrent.TimeoutException;

public class ReceiveService implements IMQService {
    private ShutdownListener mShutdownListener = cause -> {
        if (LogLevel.LOG2)
            Log.w(TAG, "ReceiveService: mConnection has shutdown");
        String hardError = "";
        String applInit = "";

        if (cause.isHardError()) {
            hardError = "connection";
        } else {
            hardError = "channel";
        }

        if (cause.isInitiatedByApplication()) {
            applInit = "application";
        } else {
            applInit = "broker";
        }
        String string = "Connectivity to MQ has failed.  It was caused by "
                + applInit + " at the " + hardError
                + " level.  Reason received " + cause.getReason();
        Log.e(TAG, string);
        LogFile.saveLog(string, true);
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
            mChannel.addShutdownListener(mShutdownListener);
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
                Log.e(TAG, "connect mq success");
            ToastUtils.showLong("connect mq success");
        } catch (Exception e) {
            e.printStackTrace();
            if (LogLevel.LOG2)
                Log.e(TAG, "connect mq fail");
            ToastUtils.showLong("connect mq fail");
        }
    }

    private void callback(String entity) {
        RabbitMQManager.getInstance().dispatchMessage(entity);
    }

    @Override
    public void connect(ConnectionFactory factory) throws IOException, TimeoutException {
        connection = getConnection(factory);
        connection.addShutdownListener(mShutdownListener);
        ((Recoverable) connection).addRecoveryListener(new RecoveryListener() {
            @Override
            public void handleRecovery(Recoverable recoverable) {
                if (recoverable instanceof Connection) {
                    Log.e(TAG, "Connection was recovered.");
                    LogFile.saveLog("MQ已恢复连接", true);
                } else if (recoverable instanceof Channel) {
                    int channelNumber = ((Channel) recoverable).getChannelNumber();
                    Log.e(TAG, "Connection to channel #"
                            + channelNumber + " was recovered.");
                    LogFile.saveLog("MQ开始重新连接", true);
                }
            }

            @Override
            public void handleRecoveryStarted(Recoverable recoverable) {
                if (recoverable instanceof Connection) {
                    Log.e(TAG, "Connection was handleRecoveryStarted.");
                } else if (recoverable instanceof Channel) {
                    int channelNumber = ((Channel) recoverable).getChannelNumber();
                    Log.e(TAG, "Connection to channel #"
                            + channelNumber + " was handleRecoveryStarted.");
                }
            }
        });
        startSubscribe();
    }

    @Override
    public void disconnect() throws IOException, TimeoutException {
        if (connection == null || !connection.isOpen()) {
            return;
        }
        if (mChannel != null && !TextUtils.isEmpty(consumerTag)) {
            mChannel.basicCancel(consumerTag);
            mChannel.removeShutdownListener(mShutdownListener);
            mChannel.abort();
            mChannel.close();
        }
        if (connection != null) {
            connection.removeShutdownListener(mShutdownListener);
            connection.abort();
            connection.close();
        }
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
                    Log.e(TAG, "handleDelivery: start");
                service.mChannel.basicAck(envelope.getDeliveryTag(), false);
                String message = new String(body, "utf-8");
                if (LogLevel.LOG2)
                    Log.e(TAG, "handleDelivery:->  " + message);
                service.callback(message);
                if (LogLevel.LOG2)
                    Log.e(TAG, "handleDelivery: end");
            } catch (Exception e) {
                e.printStackTrace();
                if (LogLevel.LOG2)
                    Log.e(TAG, "handleDelivery: exception " + e.getMessage() + "  " + e.getCause());
            }
        }
    }

}
